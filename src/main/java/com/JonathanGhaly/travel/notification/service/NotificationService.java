package com.JonathanGhaly.travel.notification.service;

import com.JonathanGhaly.travel.notification.domain.Notification;
import com.JonathanGhaly.travel.notification.repository.NotificationRepository;

import java.util.UUID;

public interface NotificationService {
        public Notification createNotification(UUID userId, String title, String message, String type) ;
    }
