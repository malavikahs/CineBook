package com.cinebook.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "shows", indexes = {
        @Index(name = "idx_show_time", columnList = "show_time"),
        @Index(name = "idx_show_movie", columnList = "movie_id")
})
public class Show {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "movie_id")
    private Movie movie;

    @ManyToOne(optional = false)
    @JoinColumn(name = "screen_id")
    private Screen screen;

    @Column(name = "show_time", nullable = false)
    private LocalDateTime showTime;

    /** Base price of a REGULAR seat. PREMIUM = x1.5, VIP = x2 */
    private double price;
}
