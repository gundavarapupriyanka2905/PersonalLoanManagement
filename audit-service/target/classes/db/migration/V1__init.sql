CREATE TABLE audit_event (
    id CHAR(36) PRIMARY KEY,
    actor_id CHAR(36),
    action VARCHAR(60) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id VARCHAR(60),
    correlation_id VARCHAR(60),
    outcome VARCHAR(20),
    metadata_redacted VARCHAR(1000),
    event_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_entity (entity_id),
    INDEX idx_audit_entity_type (entity_type, event_time),
    INDEX idx_audit_time (event_time)
);
