package dk.aau.sw3.p32operate.presentation.dto;

import dk.aau.sw3.p32operate.business.models.NotificationType;

import java.time.LocalDateTime;

public record NotificationDTO(
        Integer id,
        Integer roomId,
        String title,
        String message,
        NotificationType type,
        LocalDateTime createdAt,
        boolean read,
        LocalDateTime readAt
) {
}
