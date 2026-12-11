package com.cinebook.service;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.Booking;
import com.cinebook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    public List<UserDto> users() {
        return userRepository.findAll().stream().map(UserService::toDto).toList();
    }

    public List<BookingDto> bookings() {
        return bookingService.all();
    }

    /** Dashboard numbers: totals, revenue by movie, last 7 days. Revenue counts CONFIRMED bookings only. */
    public Map<String, Object> stats() {
        List<Booking> all = bookingRepository.findAll();
        List<Booking> confirmed = all.stream().filter(b -> "CONFIRMED".equals(b.getStatus())).toList();

        double revenue = confirmed.stream().mapToDouble(b -> b.getTotalAmount() - b.getDiscount()).sum();
        long tickets = confirmed.stream().mapToLong(b -> b.getSeatLabels() == null ? 0 : b.getSeatLabels().split(",").length).sum();

        Map<String, double[]> byMovie = new LinkedHashMap<>();   // title -> [revenue, tickets]
        for (Booking b : confirmed) {
            double[] v = byMovie.computeIfAbsent(b.getShow().getMovie().getTitle(), k -> new double[2]);
            v[0] += b.getTotalAmount() - b.getDiscount();
            v[1] += b.getSeatLabels() == null ? 0 : b.getSeatLabels().split(",").length;
        }
        List<Map<String, Object>> revenueByMovie = byMovie.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue()[0], a.getValue()[0]))
                .limit(8)
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("movie", e.getKey());
                    m.put("revenue", round(e.getValue()[0]));
                    m.put("tickets", (long) e.getValue()[1]);
                    return m;
                }).toList();

        List<Map<String, Object>> last7 = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            List<Booking> ofDay = confirmed.stream().filter(b -> b.getCreatedAt().toLocalDate().equals(day)).toList();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("date", day.toString());
            m.put("bookings", ofDay.size());
            m.put("revenue", round(ofDay.stream().mapToDouble(b -> b.getTotalAmount() - b.getDiscount()).sum()));
            last7.add(m);
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalMovies", movieRepository.count());
        stats.put("totalTheatres", theatreRepository.count());
        stats.put("totalBookings", all.size());
        stats.put("confirmedBookings", confirmed.size());
        stats.put("cancelledBookings", all.stream().filter(b -> "CANCELLED".equals(b.getStatus())).count());
        stats.put("ticketsSold", tickets);
        stats.put("totalRevenue", round(revenue));
        stats.put("revenueByMovie", revenueByMovie);
        stats.put("last7Days", last7);
        return stats;
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
