package com.plms.audit.service;

import com.plms.audit.domain.AuditEvent;
import com.plms.audit.dto.AuditDtos.*;
import com.plms.audit.repository.AuditEventRepository;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final AuditEventRepository repo;

    public AuditService(AuditEventRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public AuditEventResponse record(CreateAuditEventRequest req) {
        String correlationId = MDC.get("correlationId");
        AuditEvent e = new AuditEvent(req.actorId(), req.action(), req.entityType(), req.entityId(),
                correlationId, req.outcome() == null ? "INFO" : req.outcome(), redact(req.metadata()));
        repo.save(e);
        return toResponse(e);
    }

    @Transactional(readOnly = true)
    public Page<AuditEventResponse> list(String entityId, String entityType, Pageable pageable) {
        Page<AuditEvent> page;
        if (entityId != null && !entityId.isBlank()) {
            page = repo.findByEntityId(entityId, pageable);
        } else if (entityType != null && !entityType.isBlank()) {
            page = repo.findByEntityType(entityType, pageable);
        } else {
            page = repo.findAll(pageable);
        }
        return page.map(this::toResponse);
    }

    private String redact(String metadata) {
        if (metadata == null) return null;
        // Never store raw secrets or full identifiers in audit metadata.
        return metadata.length() > 1000 ? metadata.substring(0, 1000) : metadata;
    }

    private AuditEventResponse toResponse(AuditEvent e) {
        return new AuditEventResponse(e.getId(), e.getActorId(), e.getAction(), e.getEntityType(),
                e.getEntityId(), e.getCorrelationId(), e.getOutcome(), e.getMetadataRedacted(), e.getEventTime());
    }
}
