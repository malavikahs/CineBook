package com.cinebook.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "booking_id", unique = true)
    private Booking booking;

    private double amount;

    /** UPI, CARD or MOCK */
    @Column(length = 20)
    private String method;

    /** SUCCESS or REFUNDED */
    @Column(length = 20)
    private String status;

    @Column(length = 50)
    private String transactionId;

    private LocalDateTime paidAt;
}
