package com.plms.audit.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_event")
public class AuditEvent {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "actor_id", length = 36)
    private String actorId;

    @Column(nullable = false, length = 60)
    private String action;

    @Column(name = "entity_type", nullable = false, length = 60)
    private String entityType;

    @Column(name = "entity_id", length = 60)
    private String entityId;

    @Column(name = "correlation_id", length = 60)
    private String correlationId;

    @Column(length = 20)
    private String outcome;

    @Column(name = "metadata_redacted", length = 1000)
    private String metadataRedacted;

    @Column(name = "event_time", nullable = false, updatable = false)
    private Instant eventTime = Instant.now();

    protected AuditEvent() {}

    public AuditEvent(String actorId, String action, String entityType, String entityId,
                      String correlationId, String outcome, String metadataRedacted) {
        this.id = UUID.randomUUID().toString();
        this.actorId = actorId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.correlationId = correlationId;
        this.outcome = outcome;
        this.metadataRedacted = metadataRedacted;
        this.eventTime = Instant.now();
    }

    public String getId() { return id; }
    public String getActorId() { return actorId; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
    public String getCorrelationId() { return correlationId; }
    public String getOutcome() { return outcome; }
    public String getMetadataRedacted() { return metadataRedacted; }
    public Instant getEventTime() { return eventTime; }
}
