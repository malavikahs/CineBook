package com.cinebook.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** All request/response objects live here as Java records (short, immutable data carriers). */
public class Dtos {

    // ---------- Auth & user ----------
    public record RegisterRequest(
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            @NotBlank @Size(min = 6, message = "Password must be at least 6 characters") String password,
            String phone) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") String email,
            @NotBlank(message = "Password is required") String password) {}

    public record AuthResponse(String token, UserDto user) {}

    public record UserDto(Long id, String name, String email, String phone, String role, String preferredGenres) {}

    public record UpdateProfileRequest(
            @NotBlank(message = "Name is required") String name,
            String phone,
            String preferredGenres) {}

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 6, message = "New password must be at least 6 characters") String newPassword) {}

    // ---------- Catalog ----------
    public record MovieRequest(
            @NotBlank(message = "Title is required") String title,
            String description,
            @NotBlank(message = "Genre is required") String genre,
            @NotBlank(message = "Language is required") String language,
            @Min(value = 1, message = "Duration must be positive") int durationMins,
            Double rating,
            String posterUrl,
            String bannerUrl,
            String trailerUrl,
            LocalDate releaseDate,
            String castMembers,
            String director,
            String status) {}

    public record TheatreRequest(
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "City is required") String city,
            String address) {}

    public record ScreenRequest(
            @NotNull(message = "Theatre is required") Long theatreId,
            @NotBlank(message = "Screen name is required") String name,
            @Min(1) @Max(26) int rows,
            @Min(1) @Max(30) int cols) {}

    public record ScreenDto(Long id, String name, Long theatreId, String theatreName, String city,
                            int totalSeats, int rows, int cols) {}

    public record ShowRequest(
            @NotNull(message = "Movie is required") Long movieId,
            @NotNull(message = "Screen is required") Long screenId,
            @NotNull(message = "Show time is required") LocalDateTime showTime,
            @Positive(message = "Price must be positive") double price) {}

    public record ShowDto(Long id, Long movieId, String movieTitle, String posterUrl, String language,
                          Long theatreId, String theatreName, String city, Long screenId, String screenName,
                          LocalDateTime showTime, double price, int totalSeats, int availableSeats) {}

    public record SeatDto(Long id, String rowLabel, int seatNumber, String type, double price, boolean booked) {}

    // ---------- Booking & payment ----------
    public record BookingRequest(
            @NotNull(message = "Show is required") Long showId,
            @NotEmpty(message = "Select at least one seat") List<Long> seatIds,
            String couponCode) {}

    public record BookingDto(Long id, String bookingRef, Long showId, Long movieId, String movieTitle,
                             String posterUrl, String theatreName, String city, String screenName,
                             LocalDateTime showTime, List<String> seats, double totalAmount, double discount,
                             double finalAmount, String couponCode, String status, LocalDateTime createdAt,
                             String paymentMethod, String transactionId, String userName, String userEmail) {}

    public record PaymentRequest(
            @NotNull(message = "Booking is required") Long bookingId,
            @NotBlank(message = "Payment method is required") String method,
            String upiId, String cardNumber, String cardName, String expiry, String cvv) {}

    // ---------- Coupons ----------
    public record CouponRequest(
            @NotBlank(message = "Code is required") String code,
            String description,
            @Min(1) @Max(100) int discountPercent,
            @PositiveOrZero double maxDiscount,
            @PositiveOrZero double minAmount,
            @NotNull(message = "Valid-till date is required") LocalDate validTill,
            boolean active) {}

    public record CouponValidateRequest(@NotBlank String code, double amount) {}

    public record CouponValidateResponse(boolean valid, String code, double discount, String message) {}

    // ---------- Reviews ----------
    public record ReviewRequest(
            @Min(value = 1, message = "Rating must be 1-5") @Max(value = 5, message = "Rating must be 1-5") int rating,
            @Size(max = 1000) String comment) {}

    public record ReviewDto(Long id, Long userId, String userName, int rating, String comment, LocalDateTime createdAt) {}
}
