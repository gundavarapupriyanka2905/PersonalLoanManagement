package com.plms.application.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "application_status_history")
public class ApplicationStatusHistory {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "application_id", nullable = false, length = 36)
    private String applicationId;

    @Column(name = "from_status", length = 40)
    private String fromStatus;

    @Column(name = "to_status", nullable = false, length = 40)
    private String toStatus;

    @Column(length = 255)
    private String note;

    @Column(name = "actor_id", length = 36)
    private String actorId;

    @Column(name = "changed_at", nullable = false, updatable = false)
    private Instant changedAt = Instant.now();

    protected ApplicationStatusHistory() {}

    public ApplicationStatusHistory(String applicationId, String fromStatus, String toStatus,
                                    String note, String actorId) {
        this.id = UUID.randomUUID().toString();
        this.applicationId = applicationId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.note = note;
        this.actorId = actorId;
        this.changedAt = Instant.now();
    }

    public String getApplicationId() { return applicationId; }
    public String getFromStatus() { return fromStatus; }
    public String getToStatus() { return toStatus; }
    public String getNote() { return note; }
    public String getActorId() { return actorId; }
    public Instant getChangedAt() { return changedAt; }
}
