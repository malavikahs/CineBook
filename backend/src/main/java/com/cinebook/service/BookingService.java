package com.cinebook.service;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.*;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

/**
 * The heart of the app: create booking (hold seats) -> pay -> confirmed, or cancel / expire.
 * Seats are protected by the unique (show_id, seat_id) constraint on booking_seats.
 */
@Service
@RequiredArgsConstructor
public class BookingService {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Pattern UPI = Pattern.compile("^[\\w.\\-]{2,}@[A-Za-z]{2,}$");
    private static final Pattern CARD = Pattern.compile("^\\d{16}$");
    private static final Pattern EXPIRY = Pattern.compile("^(0[1-9]|1[0-2])/\\d{2}$");
    private static final Pattern CVV = Pattern.compile("^\\d{3,4}$");

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final PaymentRepository paymentRepository;
    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final UserService userService;
    private final CouponService couponService;
    private final NotificationService notificationService;

    @Value("${booking.hold-minutes:10}")
    private int holdMinutes;

    // ------------------------------------------------------------------ create
    @Transactional
    public BookingDto create(String email, BookingRequest req) {
        releaseExpiredHolds();
        User user = userService.getByEmail(email);
        Show show = showRepository.findById(req.showId()).orElseThrow(() -> ApiException.notFound("Show not found"));
        if (show.getShowTime().isBefore(LocalDateTime.now())) throw ApiException.badRequest("This show has already started");

        List<Long> ids = req.seatIds().stream().distinct().toList();
        if (ids.size() > 8) throw ApiException.badRequest("You can book at most 8 seats at a time");
        List<Seat> seats = seatRepository.findAllById(ids);
        if (seats.size() != ids.size()) throw ApiException.notFound("Some seats were not found");

        Set<Long> taken = new HashSet<>(bookingSeatRepository.findBookedSeatIds(show.getId()));
        double total = 0;
        List<String> labels = new ArrayList<>();
        for (Seat s : seats) {
            if (!s.getScreen().getId().equals(show.getScreen().getId())) {
                throw ApiException.badRequest("Seat " + s.getRowLabel() + s.getSeatNumber() + " does not belong to this show");
            }
            if (taken.contains(s.getId())) {
                throw ApiException.conflict("Seat " + s.getRowLabel() + s.getSeatNumber() + " was just booked. Please pick another.");
            }
            total += ShowService.seatPrice(show, s);
            labels.add(s.getRowLabel() + s.getSeatNumber());
        }
        total = round(total);

        double discount = 0;
        String code = null;
        if (req.couponCode() != null && !req.couponCode().isBlank()) {
            CouponValidateResponse cv = couponService.validate(req.couponCode(), total);
            if (!cv.valid()) throw ApiException.badRequest(cv.message());
            discount = cv.discount();
            code = cv.code();
        }

        Booking booking = bookingRepository.save(Booking.builder()
                .bookingRef(newRef()).user(user).show(show)
                .seatLabels(String.join(",", labels))
                .totalAmount(total).discount(discount).couponCode(code)
                .status("PENDING").createdAt(LocalDateTime.now()).build());

        try {
            for (Seat s : seats) {
                bookingSeatRepository.saveAndFlush(BookingSeat.builder().booking(booking).seat(s).show(show).build());
            }
        } catch (DataIntegrityViolationException e) {
            // someone else grabbed a seat at the same moment
            throw ApiException.conflict("One of the seats was just booked by someone else. Please choose again.");
        }
        return toDto(booking);
    }

    // --------------------------------------------------------------------- pay
    @Transactional
    public BookingDto pay(String email, PaymentRequest req) {
        releaseExpiredHolds();
        Booking b = owned(email, req.bookingId());
        if (!"PENDING".equals(b.getStatus())) {
            throw ApiException.badRequest("This booking is " + b.getStatus().toLowerCase() + " and cannot be paid");
        }
        String method = req.method().trim().toUpperCase();
        switch (method) {
            case "UPI" -> {
                if (req.upiId() == null || !UPI.matcher(req.upiId().trim()).matches())
                    throw ApiException.badRequest("Enter a valid UPI ID like name@bank");
            }
            case "CARD" -> {
                String num = req.cardNumber() == null ? "" : req.cardNumber().replaceAll("\\s", "");
                if (!CARD.matcher(num).matches()) throw ApiException.badRequest("Card number must be 16 digits");
                if (req.expiry() == null || !EXPIRY.matcher(req.expiry().trim()).matches())
                    throw ApiException.badRequest("Expiry must be in MM/YY format");
                if (req.cvv() == null || !CVV.matcher(req.cvv().trim()).matches())
                    throw ApiException.badRequest("CVV must be 3 or 4 digits");
            }
            case "MOCK" -> { /* always succeeds - for demos */ }
            default -> throw ApiException.badRequest("Unsupported payment method");
        }

        double amount = round(b.getTotalAmount() - b.getDiscount());
        paymentRepository.save(Payment.builder()
                .booking(b).amount(amount).method(method).status("SUCCESS")
                .transactionId("TXN" + System.currentTimeMillis() + (100 + RANDOM.nextInt(900)))
                .paidAt(LocalDateTime.now()).build());
        b.setStatus("CONFIRMED");
        bookingRepository.save(b);

        notificationService.notify(b.getUser(), "Booking " + b.getBookingRef() + " confirmed for "
                + b.getShow().getMovie().getTitle() + " (" + b.getSeatLabels() + "). Enjoy the show!");
        return toDto(b);
    }

    // ------------------------------------------------------------------ cancel
    @Transactional
    public BookingDto cancel(String email, Long bookingId) {
        Booking b = owned(email, bookingId);
        if (!List.of("PENDING", "CONFIRMED").contains(b.getStatus())) {
            throw ApiException.badRequest("This booking is already " + b.getStatus().toLowerCase());
        }
        if ("CONFIRMED".equals(b.getStatus())
                && b.getShow().getShowTime().isBefore(LocalDateTime.now().plusHours(2))) {
            throw ApiException.badRequest("Confirmed bookings cannot be cancelled within 2 hours of the show");
        }
        boolean wasPaid = "CONFIRMED".equals(b.getStatus());
        bookingSeatRepository.deleteByBookingId(b.getId());   // frees the seats
        b.setStatus("CANCELLED");
        bookingRepository.save(b);
        paymentRepository.findByBookingId(b.getId()).ifPresent(p -> {
            p.setStatus("REFUNDED");
            paymentRepository.save(p);
        });
        notificationService.notify(b.getUser(), "Booking " + b.getBookingRef() + " cancelled."
                + (wasPaid ? " Your refund will reach you in 3-5 working days." : ""));
        return toDto(b);
    }

    // ------------------------------------------------------------------- reads
    public List<BookingDto> myBookings(String email) {
        User u = userService.getByEmail(email);
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(u.getId()).stream().map(this::toDto).toList();
    }

    public BookingDto getMine(String email, Long id) {
        return toDto(owned(email, id));
    }

    public List<BookingDto> all() {
        return bookingRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toDto).toList();
    }

    // --------------------------------------------------------- expire old holds
    /** Unpaid bookings older than hold-minutes release their seats. Also runs every minute. */
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void releaseExpiredHolds() {
        List<Booking> expired = bookingRepository.findByStatusAndCreatedAtBefore(
                "PENDING", LocalDateTime.now().minusMinutes(holdMinutes));
        for (Booking b : expired) {
            bookingSeatRepository.deleteByBookingId(b.getId());
            b.setStatus("EXPIRED");
            bookingRepository.save(b);
        }
    }

    // ----------------------------------------------------------------- helpers
    private Booking owned(String email, Long id) {
        User u = userService.getByEmail(email);
        Booking b = bookingRepository.findById(id).orElseThrow(() -> ApiException.notFound("Booking not found"));
        if (!b.getUser().getId().equals(u.getId())) throw ApiException.forbidden("This is not your booking");
        return b;
    }

    public BookingDto toDto(Booking b) {
        Show s = b.getShow();
        Payment p = paymentRepository.findByBookingId(b.getId()).orElse(null);
        List<String> seats = b.getSeatLabels() == null || b.getSeatLabels().isBlank()
                ? List.of() : Arrays.asList(b.getSeatLabels().split(","));
        return new BookingDto(b.getId(), b.getBookingRef(), s.getId(), s.getMovie().getId(), s.getMovie().getTitle(),
                s.getMovie().getPosterUrl(), s.getScreen().getTheatre().getName(), s.getScreen().getTheatre().getCity(),
                s.getScreen().getName(), s.getShowTime(), seats, b.getTotalAmount(), b.getDiscount(),
                round(b.getTotalAmount() - b.getDiscount()), b.getCouponCode(), b.getStatus(), b.getCreatedAt(),
                p == null ? null : p.getMethod(), p == null ? null : p.getTransactionId(),
                b.getUser().getName(), b.getUser().getEmail());
    }

    private String newRef() {
        StringBuilder sb = new StringBuilder("CB");
        for (int i = 0; i < 8; i++) sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        return sb.toString();
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
