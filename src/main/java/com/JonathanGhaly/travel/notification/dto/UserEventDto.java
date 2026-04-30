package com.JonathanGhaly.travel.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserEventDto {
    private UUID userId;
    private String email;
    private String username;
    private String status; // e.g., "REGISTERED"
    private Instant timestamp;
}