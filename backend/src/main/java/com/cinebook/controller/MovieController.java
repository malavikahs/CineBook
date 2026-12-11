package com.cinebook.controller;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.Movie;
import com.cinebook.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/** Public movie browsing + AI features + reviews. */
@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;
    private final RecommendationService recommendationService;
    private final ReviewService reviewService;

    @GetMapping
    public List<Movie> list(@RequestParam(required = false) String status) {
        return movieService.list(status);
    }

    @GetMapping("/search")
    public List<Movie> search(@RequestParam(required = false) String q,
                              @RequestParam(required = false) String language,
                              @RequestParam(required = false) String genre) {
        return movieService.search(q, language, genre);
    }

    @GetMapping("/smart-search")
    public List<Movie> smartSearch(@RequestParam String q) {
        return recommendationService.smartSearch(q);
    }

    @GetMapping("/trending")
    public List<Movie> trending() {
        return recommendationService.trending(8);
    }

    @GetMapping("/{id}")
    public Movie get(@PathVariable Long id) {
        return movieService.get(id);
    }

    @GetMapping("/{id}/similar")
    public List<Movie> similar(@PathVariable Long id) {
        return recommendationService.similar(id, 6);
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewDto> reviews(@PathVariable Long id) {
        return reviewService.list(id);
    }

    @PostMapping("/{id}/reviews")
    public ReviewDto addReview(@PathVariable Long id, Principal p, @Valid @RequestBody ReviewRequest req) {
        return reviewService.save(p.getName(), id, req);
    }
}
