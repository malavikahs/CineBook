package com.cinebook.controller;

import com.cinebook.dto.Dtos.*;
import com.cinebook.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/api/bookings")
    public ResponseEntity<BookingDto> create(Principal p, @Valid @RequestBody BookingRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.create(p.getName(), req));
    }

    @GetMapping("/api/bookings/my")
    public List<BookingDto> mine(Principal p) {
        return bookingService.myBookings(p.getName());
    }

    @GetMapping("/api/bookings/{id}")
    public BookingDto get(Principal p, @PathVariable Long id) {
        return bookingService.getMine(p.getName(), id);
    }

    @PutMapping("/api/bookings/{id}/cancel")
    public BookingDto cancel(Principal p, @PathVariable Long id) {
        return bookingService.cancel(p.getName(), id);
    }

    @PostMapping("/api/payments/pay")
    public BookingDto pay(Principal p, @Valid @RequestBody PaymentRequest req) {
        return bookingService.pay(p.getName(), req);
    }
}
