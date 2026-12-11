package com.cinebook.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 20)
    private String phone;

    /** Comma separated favourite genres, e.g. "Action,Comedy" (used by recommendations) */
    @Column(length = 300)
    private String preferredGenres;

    @ManyToOne(optional = false)
    @JoinColumn(name = "role_id")
    private Role role;

    private LocalDateTime createdAt;
}
