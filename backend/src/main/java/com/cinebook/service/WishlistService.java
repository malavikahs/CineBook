package com.cinebook.service;

import com.cinebook.entity.*;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final MovieRepository movieRepository;
    private final UserService userService;

    public List<Movie> list(String email) {
        User u = userService.getByEmail(email);
        return wishlistRepository.findByUserId(u.getId()).stream().map(Wishlist::getMovie).toList();
    }

    @Transactional
    public void add(String email, Long movieId) {
        User u = userService.getByEmail(email);
        Movie m = movieRepository.findById(movieId).orElseThrow(() -> ApiException.notFound("Movie not found"));
        if (!wishlistRepository.existsByUserIdAndMovieId(u.getId(), movieId)) {
            wishlistRepository.save(Wishlist.builder().user(u).movie(m).build());
        }
    }

    @Transactional
    public void remove(String email, Long movieId) {
        User u = userService.getByEmail(email);
        wishlistRepository.deleteByUserIdAndMovieId(u.getId(), movieId);
    }
}
