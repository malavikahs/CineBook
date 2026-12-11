package com.cinebook.repository;

import com.cinebook.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {
    @Query("select distinct t.city from Theatre t order by t.city")
    List<String> findCities();
}
