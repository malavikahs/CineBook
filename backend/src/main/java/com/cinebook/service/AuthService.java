package com.cinebook.service;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.Role;
import com.cinebook.entity.User;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.RoleRepository;
import com.cinebook.repository.UserRepository;
import com.cinebook.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final NotificationService notificationService;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }
        Role role = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> ApiException.badRequest("Default role missing"));
        User user = userRepository.save(User.builder()
                .name(req.name().trim())
                .email(email)
                .password(passwordEncoder.encode(req.password()))   // never store plain passwords
                .phone(req.phone())
                .role(role)
                .createdAt(LocalDateTime.now())
                .build());
        notificationService.notify(user, "Welcome to CineBook, " + user.getName() + "! Use code WELCOME50 on your first booking.");
        return new AuthResponse(jwtUtil.generateToken(email, role.getName()), UserService.toDto(user));
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw ApiException.unauthorized("Invalid email or password");
        }
        return new AuthResponse(jwtUtil.generateToken(user.getEmail(), user.getRole().getName()),
                UserService.toDto(user));
    }
}
