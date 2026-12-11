package com.cinebook.repository;

import com.cinebook.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;

public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieIdAndShowTimeBetweenOrderByShowTime(Long movieId, LocalDateTime from, LocalDateTime to);
    List<Show> findByShowTimeAfterOrderByShowTime(LocalDateTime time);
    List<Show> findByScreenIdAndShowTimeBetween(Long screenId, LocalDateTime from, LocalDateTime to);
}
