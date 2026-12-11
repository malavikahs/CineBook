package com.cinebook.controller;

import com.cinebook.entity.Movie;
import com.cinebook.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public List<Movie> list(Principal p) {
        return wishlistService.list(p.getName());
    }

    @PostMapping("/{movieId}")
    public Map<String, String> add(Principal p, @PathVariable Long movieId) {
        wishlistService.add(p.getName(), movieId);
        return Map.of("message", "Added to wishlist");
    }

    @DeleteMapping("/{movieId}")
    public Map<String, String> remove(Principal p, @PathVariable Long movieId) {
        wishlistService.remove(p.getName(), movieId);
        return Map.of("message", "Removed from wishlist");
    }
}
