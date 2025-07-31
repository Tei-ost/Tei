package com.example.login.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "admins")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    private String displayName;

    @Column(unique = true)
    private String email;

    @Column(unique = true)
    private String phone;

    private String role = "ADMIN";

    private int failedAttempt;
    private boolean accountLocked;
    private LocalDateTime lockTime;

    private LocalDateTime createdAt = LocalDateTime.now();
}
