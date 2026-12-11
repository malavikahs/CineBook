package com.cinebook.repository;

import com.cinebook.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;

public interface BookingSeatRepository extends JpaRepository<BookingSeat, Long> {
    @Query("select bs.seat.id from BookingSeat bs where bs.show.id = :showId")
    List<Long> findBookedSeatIds(@Param("showId") Long showId);

    long countByShowId(Long showId);
    void deleteByBookingId(Long bookingId);
}
