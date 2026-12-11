package com.cinebook.repository;

import com.cinebook.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByMovieIdOrderByCreatedAtDesc(Long movieId);
    List<Review> findByUserId(Long userId);
    Optional<Review> findByUserIdAndMovieId(Long userId, Long movieId);
}
