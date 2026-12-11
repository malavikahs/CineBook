package com.cinebook.controller;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.*;
import com.cinebook.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Every endpoint here needs ROLE_ADMIN (enforced in SecurityConfig for /api/admin/**). */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MovieService movieService;
    private final TheatreService theatreService;
    private final ShowService showService;
    private final CouponService couponService;
    private final AdminService adminService;

    private static final Map<String, String> OK = Map.of("message", "Deleted");

    // ----- movies
    @PostMapping("/movies")
    public ResponseEntity<Movie> addMovie(@Valid @RequestBody MovieRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.create(r));
    }
    @PutMapping("/movies/{id}")
    public Movie updateMovie(@PathVariable Long id, @Valid @RequestBody MovieRequest r) { return movieService.update(id, r); }
    @DeleteMapping("/movies/{id}")
    public Map<String, String> deleteMovie(@PathVariable Long id) { movieService.delete(id); return OK; }

    // ----- theatres
    @PostMapping("/theatres")
    public ResponseEntity<Theatre> addTheatre(@Valid @RequestBody TheatreRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theatreService.create(r));
    }
    @PutMapping("/theatres/{id}")
    public Theatre updateTheatre(@PathVariable Long id, @Valid @RequestBody TheatreRequest r) { return theatreService.update(id, r); }
    @DeleteMapping("/theatres/{id}")
    public Map<String, String> deleteTheatre(@PathVariable Long id) { theatreService.delete(id); return OK; }

    // ----- screens (+ seats)
    @GetMapping("/screens")
    public List<ScreenDto> screens() { return theatreService.screens(); }
    @PostMapping("/screens")
    public ResponseEntity<ScreenDto> addScreen(@Valid @RequestBody ScreenRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(theatreService.createScreen(r));
    }
    @DeleteMapping("/screens/{id}")
    public Map<String, String> deleteScreen(@PathVariable Long id) { theatreService.deleteScreen(id); return OK; }
    @GetMapping("/screens/{id}/seats")
    public List<Seat> seats(@PathVariable Long id) { return theatreService.seatsOfScreen(id); }

    // ----- shows
    @GetMapping("/shows")
    public List<ShowDto> shows() { return showService.upcomingForAdmin(); }
    @PostMapping("/shows")
    public ResponseEntity<ShowDto> addShow(@Valid @RequestBody ShowRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(showService.create(r));
    }
    @DeleteMapping("/shows/{id}")
    public Map<String, String> deleteShow(@PathVariable Long id) { showService.delete(id); return OK; }

    // ----- coupons
    @GetMapping("/coupons")
    public List<Coupon> coupons() { return couponService.listAll(); }
    @PostMapping("/coupons")
    public ResponseEntity<Coupon> addCoupon(@Valid @RequestBody CouponRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(couponService.create(r));
    }
    @PutMapping("/coupons/{id}")
    public Coupon updateCoupon(@PathVariable Long id, @Valid @RequestBody CouponRequest r) { return couponService.update(id, r); }
    @DeleteMapping("/coupons/{id}")
    public Map<String, String> deleteCoupon(@PathVariable Long id) { couponService.delete(id); return OK; }

    // ----- users, bookings, stats
    @GetMapping("/users")
    public List<UserDto> users() { return adminService.users(); }
    @GetMapping("/bookings")
    public List<BookingDto> bookings() { return adminService.bookings(); }
    @GetMapping("/stats")
    public Map<String, Object> stats() { return adminService.stats(); }
}
