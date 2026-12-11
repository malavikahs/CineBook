package com.cinebook.service;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.*;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final UserService userService;

    public List<ReviewDto> list(Long movieId) {
        return reviewRepository.findByMovieIdOrderByCreatedAtDesc(movieId).stream().map(this::toDto).toList();
    }

    /** One review per user per movie: posting again updates the old one. Movie rating = average of reviews. */
    @Transactional
    public ReviewDto save(String email, Long movieId, ReviewRequest req) {
        User user = userService.getByEmail(email);
        Movie movie = movieRepository.findById(movieId).orElseThrow(() -> ApiException.notFound("Movie not found"));
        Review review = reviewRepository.findByUserIdAndMovieId(user.getId(), movieId)
                .orElseGet(() -> Review.builder().user(user).movie(movie).build());
        review.setRating(req.rating());
        review.setComment(req.comment());
        review.setCreatedAt(LocalDateTime.now());
        review = reviewRepository.save(review);

        double avg = reviewRepository.findByMovieIdOrderByCreatedAtDesc(movieId).stream()
                .mapToInt(Review::getRating).average().orElse(0);
        movie.setRating(Math.round(avg * 20.0) / 10.0);   // 1-5 stars -> 0-10 scale, 1 decimal
        movieRepository.save(movie);
        return toDto(review);
    }

    private ReviewDto toDto(Review r) {
        return new ReviewDto(r.getId(), r.getUser().getId(), r.getUser().getName(),
                r.getRating(), r.getComment(), r.getCreatedAt());
    }
}
