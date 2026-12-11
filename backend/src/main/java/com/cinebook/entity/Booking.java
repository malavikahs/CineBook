package com.cinebook.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_booking_user", columnList = "user_id"),
        @Index(name = "idx_booking_status", columnList = "status")
})
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String bookingRef;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "show_id")
    private Show show;

    /** e.g. "A1,A2,B5" - kept so history still shows seats after cancellation */
    @Column(length = 200)
    private String seatLabels;

    private double totalAmount;
    private double discount;

    @Column(length = 30)
    private String couponCode;

    /** PENDING, CONFIRMED, CANCELLED, EXPIRED */
    @Column(nullable = false, length = 20)
    private String status;

    private LocalDateTime createdAt;
}
