package com.JonathanGhaly.travel.notification.service.impl;

import com.JonathanGhaly.travel.notification.domain.Notification;
import com.JonathanGhaly.travel.notification.repository.NotificationRepository;
import com.JonathanGhaly.travel.notification.service.NotificationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@AllArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;

    @Override
    public Notification createNotification(UUID userId, String title, String message, String type) {

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setStatus("PENDING");
        notification.setCreatedAt(Instant.now());

        return notificationRepository.save(notification);
    }
}
