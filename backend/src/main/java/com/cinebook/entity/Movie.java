package com.cinebook.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "movies", indexes = {
        @Index(name = "idx_movie_title", columnList = "title"),
        @Index(name = "idx_movie_language", columnList = "language"),
        @Index(name = "idx_movie_status", columnList = "status")
})
public class Movie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    /** Comma separated genres, e.g. "Action,Thriller" */
    @Column(nullable = false, length = 150)
    private String genre;

    @Column(nullable = false, length = 50)
    private String language;

    private int durationMins;
    private double rating;

    @Column(length = 500)
    private String posterUrl;
    @Column(length = 500)
    private String bannerUrl;
    @Column(length = 500)
    private String trailerUrl;

    private LocalDate releaseDate;

    @Column(length = 500)
    private String castMembers;
    @Column(length = 100)
    private String director;

    /** NOW_SHOWING or UPCOMING */
    @Column(nullable = false, length = 20)
    private String status;

    private LocalDateTime createdAt;
}
