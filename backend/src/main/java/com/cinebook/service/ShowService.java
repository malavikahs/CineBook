package com.cinebook.service;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.*;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final BookingService bookingService;

    /** PREMIUM seats cost 1.5x and VIP seats 2x the show's base price. */
    public static double seatPrice(Show show, Seat seat) {
        double mult = switch (seat.getType()) {
            case "PREMIUM" -> 1.5;
            case "VIP" -> 2.0;
            default -> 1.0;
        };
        return Math.round(show.getPrice() * mult * 100.0) / 100.0;
    }

    public ShowDto toDto(Show s) {
        Screen sc = s.getScreen();
        long booked = bookingSeatRepository.countByShowId(s.getId());
        return new ShowDto(s.getId(), s.getMovie().getId(), s.getMovie().getTitle(), s.getMovie().getPosterUrl(),
                s.getMovie().getLanguage(), sc.getTheatre().getId(), sc.getTheatre().getName(),
                sc.getTheatre().getCity(), sc.getId(), sc.getName(), s.getShowTime(), s.getPrice(),
                sc.getTotalSeats(), (int) (sc.getTotalSeats() - booked));
    }

    /** Shows of one movie on one date (default: next 7 days), optionally filtered by city. */
    public List<ShowDto> search(Long movieId, String city, LocalDate date) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = date == null ? now : date.atStartOfDay();
        LocalDateTime to = date == null ? now.plusDays(7) : date.plusDays(1).atStartOfDay();
        if (from.isBefore(now)) from = now;
        List<Show> shows = movieId != null
                ? showRepository.findByMovieIdAndShowTimeBetweenOrderByShowTime(movieId, from, to)
                : showRepository.findByShowTimeAfterOrderByShowTime(from).stream()
                        .filter(s -> s.getShowTime().isBefore(to)).toList();
        return shows.stream()
                .filter(s -> city == null || city.isBlank()
                        || s.getScreen().getTheatre().getCity().equalsIgnoreCase(city))
                .map(this::toDto).toList();
    }

    public ShowDto get(Long id) {
        return toDto(find(id));
    }

    public Show find(Long id) {
        return showRepository.findById(id).orElseThrow(() -> ApiException.notFound("Show not found"));
    }

    /** Seat map of a show: every seat of the screen with a booked flag. */
    public List<SeatDto> seats(Long showId) {
        bookingService.releaseExpiredHolds();
        Show show = find(showId);
        Set<Long> booked = new HashSet<>(bookingSeatRepository.findBookedSeatIds(showId));
        return seatRepository.findByScreenIdOrderByRowLabelAscSeatNumberAsc(show.getScreen().getId()).stream()
                .map(s -> new SeatDto(s.getId(), s.getRowLabel(), s.getSeatNumber(), s.getType(),
                        seatPrice(show, s), booked.contains(s.getId())))
                .toList();
    }

    public List<ShowDto> upcomingForAdmin() {
        return showRepository.findByShowTimeAfterOrderByShowTime(LocalDateTime.now().minusDays(1))
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public ShowDto create(ShowRequest r) {
        Movie movie = movieRepository.findById(r.movieId()).orElseThrow(() -> ApiException.notFound("Movie not found"));
        Screen screen = screenRepository.findById(r.screenId()).orElseThrow(() -> ApiException.notFound("Screen not found"));
        // a screen cannot play two shows within 3 hours of each other
        boolean clash = !showRepository.findByScreenIdAndShowTimeBetween(
                screen.getId(), r.showTime().minusHours(3), r.showTime().plusHours(3)).isEmpty();
        if (clash) throw ApiException.conflict("This screen already has a show within 3 hours of that time");
        Show show = showRepository.save(Show.builder()
                .movie(movie).screen(screen).showTime(r.showTime()).price(r.price()).build());
        return toDto(show);
    }

    @Transactional
    public void delete(Long id) {
        try {
            showRepository.deleteById(id);
            showRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw ApiException.conflict("This show has bookings and cannot be deleted");
        }
    }
}
