package com.JonathanGhaly.travel.notification.controller;

import com.JonathanGhaly.travel.notification.domain.Notification;
import com.JonathanGhaly.travel.notification.dto.NotificationDTO;
import com.JonathanGhaly.travel.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;

    @GetMapping("/user/{userId}")
    public List<NotificationDTO> getUserNotifications(@PathVariable UUID userId) {

        // SECURITY: Validate the requested ID matches the JWT Subject (Prevents IDOR)
        String currentUserId = getCurrentUserId();
        if (!userId.toString().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access Denied: You cannot view notifications for other users.");
        }

        // Fetch and map entity to DTO (Prevents Entity Leakage)
        return notificationRepository.findByUserId(userId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    private String getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken().getSubject(); // subject = userId in Keycloak
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
    }

    private NotificationDTO mapToDto(Notification entity) {
        return new NotificationDTO(
                entity.getUuid(),
                entity.getUserId(),
                entity.getTitle(),
                entity.getMessage(),
                entity.getType(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}