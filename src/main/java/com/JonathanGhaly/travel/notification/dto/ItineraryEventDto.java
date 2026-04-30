package com.JonathanGhaly.travel.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItineraryEventDto {
    private UUID itineraryId;
    private UUID userId;
    private String status; // e.g., CREATED, UPDATED, DELETED
    private long timestamp;
}