package com.cinebook.repository;

import com.cinebook.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByStatusOrderByRatingDesc(String status);
}
