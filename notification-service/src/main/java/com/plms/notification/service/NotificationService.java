package com.plms.notification.service;

import com.plms.common.exception.ForbiddenException;
import com.plms.common.exception.ResourceNotFoundException;
import com.plms.notification.domain.DeliveryAttempt;
import com.plms.notification.domain.Notification;
import com.plms.notification.dto.NotificationDtos.*;
import com.plms.notification.repository.DeliveryAttemptRepository;
import com.plms.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notifications;
    private final DeliveryAttemptRepository attempts;

    public NotificationService(NotificationRepository notifications, DeliveryAttemptRepository attempts) {
        this.notifications = notifications;
        this.attempts = attempts;
    }

    @Transactional
    public NotificationResponse create(CreateNotificationRequest req) {
        Notification n = new Notification(req.userId(), req.type(), req.title(), req.message());
        notifications.save(n);
        String channel = req.channel() == null ? "IN_APP" : req.channel();
        // Mock delivery: a real deployment would call an email/SMS provider here.
        attempts.save(new DeliveryAttempt(n.getId(), channel, req.recipient(), "SENT"));
        log.info("Notification {} created for user {} via {}", n.getType(), req.userId(), channel);
        return toResponse(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listForUser(String userId) {
        return notifications.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(String userId) {
        return notifications.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markRead(String id, String userId) {
        Notification n = notifications.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!n.getUserId().equals(userId)) {
            throw new ForbiddenException("You cannot modify this notification.");
        }
        n.setRead(true);
        notifications.save(n);
    }

    private NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(n.getId(), n.getType(), n.getTitle(), n.getMessage(),
                n.isRead(), n.getCreatedAt());
    }
}
