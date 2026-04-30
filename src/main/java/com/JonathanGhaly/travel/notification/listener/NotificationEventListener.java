package com.JonathanGhaly.travel.notification.listener;

import com.JonathanGhaly.travel.notification.dto.BookingEventDto;
import com.JonathanGhaly.travel.notification.dto.ItineraryEventDto;
import com.JonathanGhaly.travel.notification.dto.PoiEventDto;
import com.JonathanGhaly.travel.notification.dto.UserEventDto;
import com.JonathanGhaly.travel.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;

    @KafkaListener(topics = "poi-events", groupId = "notification-service")
    public void handlePoiEvent(PoiEventDto event) {
        log.info("Received POI Event: {} - {}", event.getPoiId(), event.getName());

        /* * ARCHITECTURAL NOTE:
         * Because POIs don't belong to a specific user, we assign this to a
         * "System Broadcast" UUID. Your frontend can fetch notifications for
         * this specific ID to show a global "New Places Added!" feed to everyone.
         */
        UUID systemBroadcastId = UUID.fromString("00000000-0000-0000-0000-000000000000");

        notificationService.createNotification(
                systemBroadcastId,
                "New Place Discovered!",
                "Check out the latest addition to our platform: " + event.getName() + " in the " + event.getCategory() + " category.",
                "POI_ANNOUNCEMENT"
        );
    }
    @KafkaListener(topics = "itinerary-events", groupId = "notification-service")
    public void handleItineraryEvent(ItineraryEventDto event) {
        log.info("Received Itinerary Event: {}", event);

        if ("UPDATED".equals(event.getStatus())) {
            notificationService.createNotification(
                    event.getUserId(),
                    "Itinerary Updated",
                    "Your itinerary has been successfully updated.",
                    "ITINERARY_UPDATE"
            );
        } else if ("CREATED".equals(event.getStatus())) {
            notificationService.createNotification(
                    event.getUserId(),
                    "Itinerary Created",
                    "Your new itinerary has been successfully created.",
                    "ITINERARY_CREATE"
            );
        }
    }

    @KafkaListener(topics = "booking-events", groupId = "notification-service")
    public void handleBookingEvent(BookingEventDto event) {
        log.info("Received Booking Event: {}", event);

        if ("CREATED".equals(event.getStatus())) {
            notificationService.createNotification(
                    event.getUserId(),
                    "Booking Confirmed",
                    "Your booking has been successfully created.",
                    "BOOKING_CONFIRMED"
            );
        } else if ("UPDATED".equals(event.getStatus())) {
            notificationService.createNotification(
                    event.getUserId(),
                    "Booking Updated",
                    "There was an update to your recent booking.",
                    "BOOKING_UPDATED"
            );
        }
    }

    @KafkaListener(topics = "user-events", groupId = "notification-service")
    public void handleUserEvent(UserEventDto event) {
        log.info("Received User Event: {}", event);

        if ("REGISTERED".equals(event.getStatus())) {
            notificationService.createNotification(
                    event.getUserId(),
                    "Welcome to Travel Platform!",
                    "Hi " + event.getUsername() + ", your account has been successfully created. Start planning your next trip today!",
                    "WELCOME"
            );
        }
    }
}