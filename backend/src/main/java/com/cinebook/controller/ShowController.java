package com.cinebook.controller;

import com.cinebook.dto.Dtos.*;
import com.cinebook.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
public class ShowController {

    private final ShowService showService;

    /** GET /api/shows?movieId=1&city=Bengaluru&date=2026-12-12 */
    @GetMapping
    public List<ShowDto> search(@RequestParam(required = false) Long movieId,
                                @RequestParam(required = false) String city,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return showService.search(movieId, city, date);
    }

    @GetMapping("/{id}")
    public ShowDto get(@PathVariable Long id) {
        return showService.get(id);
    }

    @GetMapping("/{id}/seats")
    public List<SeatDto> seats(@PathVariable Long id) {
        return showService.seats(id);
    }
}
