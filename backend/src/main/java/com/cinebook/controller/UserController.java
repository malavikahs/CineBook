package com.cinebook.controller;

import com.cinebook.dto.Dtos.*;
import com.cinebook.entity.Notification;
import com.cinebook.service.NotificationService;
import com.cinebook.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/** Profile + notifications of the logged-in user. */
@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final NotificationService notificationService;

    @GetMapping("/api/users/me")
    public UserDto me(Principal p) {
        return userService.me(p.getName());
    }

    @PutMapping("/api/users/me")
    public UserDto update(Principal p, @Valid @RequestBody UpdateProfileRequest req) {
        return userService.update(p.getName(), req);
    }

    @PutMapping("/api/users/me/password")
    public Map<String, String> changePassword(Principal p, @Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(p.getName(), req);
        return Map.of("message", "Password updated");
    }

    @GetMapping("/api/notifications")
    public List<Notification> notifications(Principal p) {
        return notificationService.list(p.getName());
    }

    @PutMapping("/api/notifications/read-all")
    public Map<String, String> readAll(Principal p) {
        notificationService.markAllRead(p.getName());
        return Map.of("message", "Marked as read");
    }
}
