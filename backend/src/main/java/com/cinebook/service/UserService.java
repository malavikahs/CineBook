package com.cinebook.service;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.User;
import com.cinebook.exception.ApiException;
import com.cinebook.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> ApiException.unauthorized("User not found. Please login again."));
    }

    public static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                u.getRole().getName(), u.getPreferredGenres());
    }

    public UserDto me(String email) {
        return toDto(getByEmail(email));
    }

    @Transactional
    public UserDto update(String email, UpdateProfileRequest req) {
        User u = getByEmail(email);
        u.setName(req.name().trim());
        u.setPhone(req.phone());
        u.setPreferredGenres(req.preferredGenres());
        return toDto(userRepository.save(u));
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest req) {
        User u = getByEmail(email);
        if (!passwordEncoder.matches(req.currentPassword(), u.getPassword())) {
            throw ApiException.badRequest("Current password is incorrect");
        }
        u.setPassword(passwordEncoder.encode(req.newPassword()));
        userRepository.save(u);
    }
}
