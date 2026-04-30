package com.JonathanGhaly.travel.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDTO {

    private UUID uuid;
    private UUID userId;
    private String title;
    private String message;
    private String type;
    private String status;
    private Instant createdAt;
}