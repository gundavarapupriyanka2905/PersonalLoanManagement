package com.plms.audit.web;

import com.plms.audit.dto.AuditDtos.*;
import com.plms.audit.service.AuditService;
import com.plms.common.web.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuditController {

    private final AuditService service;

    public AuditController(AuditService service) {
        this.service = service;
    }

    @PostMapping("/api/v1/audit-events")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER','CREDIT_ANALYST','DOCUMENT_VERIFIER','LOAN_APPROVER','FINANCE_OFFICER','ADMIN')")
    public ResponseEntity<AuditEventResponse> record(@Valid @RequestBody CreateAuditEventRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.record(req));
    }

    @GetMapping("/api/v1/audit-events")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<AuditEventResponse> list(@RequestParam(required = false) String entityId,
                                                 @RequestParam(required = false) String entityType,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("eventTime").descending());
        return PageResponse.from(service.list(entityId, entityType, pageable));
    }

    @GetMapping("/api/v1/reports/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<AuditEventResponse> auditReport(@RequestParam(required = false) String entityType,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("eventTime").descending());
        return PageResponse.from(service.list(null, entityType, pageable));
    }
}
