package com.cinebook.repository;

import com.cinebook.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findByStatusAndCreatedAtBefore(String status, LocalDateTime time);
    List<Booking> findByStatus(String status);

    @Query("select b.show.movie.id, count(b) from Booking b where b.status = 'CONFIRMED' and b.createdAt >= :since group by b.show.movie.id order by count(b) desc")
    List<Object[]> trendingMovieIds(@Param("since") LocalDateTime since);
}
