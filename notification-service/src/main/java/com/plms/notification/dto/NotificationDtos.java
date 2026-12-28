package com.plms.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class NotificationDtos {
    private NotificationDtos() {}

    public record CreateNotificationRequest(
            @NotBlank String userId,
            @NotBlank @Size(max = 40) String type,
            @NotBlank @Size(max = 150) String title,
            @NotBlank @Size(max = 500) String message,
            String channel,
            String recipient) {}

    public record NotificationResponse(
            String id, String type, String title, String message, boolean read, Instant createdAt) {}

    public record UnreadCountResponse(long unread) {}

    public record MessageResponse(String message) {}
}
