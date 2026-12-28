package com.plms.audit.repository;

import com.plms.audit.domain.AuditEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEventRepository extends JpaRepository<AuditEvent, String> {
    Page<AuditEvent> findByEntityId(String entityId, Pageable pageable);
    Page<AuditEvent> findByEntityType(String entityType, Pageable pageable);
}
