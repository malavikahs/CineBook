package com.cinebook.service;

import com.cinebook.entity.Notification;
import com.cinebook.entity.User;
import com.cinebook.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserService userService;

    public void notify(User user, String message) {
        notificationRepository.save(Notification.builder()
                .user(user).message(message).seen(false).createdAt(LocalDateTime.now()).build());
    }

    public List<Notification> list(String email) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userService.getByEmail(email).getId());
    }

    @Transactional
    public void markAllRead(String email) {
        List<Notification> list = list(email);
        list.forEach(n -> n.setSeen(true));
        notificationRepository.saveAll(list);
    }
}
