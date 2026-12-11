package com.cinebook.controller;

import com.cinebook.entity.Movie;
import com.cinebook.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping
    public List<Movie> recommended(Principal p) {
        return recommendationService.recommend(p.getName(), 8);
    }
}
