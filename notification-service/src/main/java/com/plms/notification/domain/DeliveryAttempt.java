package com.plms.notification.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "delivery_attempt")
public class DeliveryAttempt {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "notification_id", nullable = false, length = 36)
    private String notificationId;

    @Column(nullable = false, length = 20)
    private String channel;

    @Column(length = 150)
    private String recipient;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected DeliveryAttempt() {}

    public DeliveryAttempt(String notificationId, String channel, String recipient, String status) {
        this.id = UUID.randomUUID().toString();
        this.notificationId = notificationId;
        this.channel = channel;
        this.recipient = recipient;
        this.status = status;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
}
