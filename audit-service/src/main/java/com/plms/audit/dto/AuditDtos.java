package com.plms.audit.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public final class AuditDtos {
    private AuditDtos() {}

    public record CreateAuditEventRequest(
            String actorId,
            @NotBlank String action,
            @NotBlank String entityType,
            String entityId,
            String outcome,
            String metadata) {}

    public record AuditEventResponse(
            String id, String actorId, String action, String entityType, String entityId,
            String correlationId, String outcome, String metadata, Instant eventTime) {}
}
