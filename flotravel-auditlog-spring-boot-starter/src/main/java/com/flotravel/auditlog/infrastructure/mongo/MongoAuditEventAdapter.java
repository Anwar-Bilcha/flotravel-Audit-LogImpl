package com.flotravel.auditlog.infrastructure.mongo;

import com.flotravel.auditlog.application.AuditEventPort;
import com.flotravel.auditlog.domain.AuditEventEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * MongoDB adapter implementing AuditEventPort.
 * This is the infrastructure adapter for persisting audit events to MongoDB.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MongoAuditEventAdapter implements AuditEventPort {
    
    private final AuditEventRepository auditEventRepository;
    
    @Override
    public void save(AuditEventEntity auditEvent) {
        try {
            auditEventRepository.save(auditEvent);
            log.debug("Audit event persisted to MongoDB: {}", auditEvent.getId());
        } catch (Exception e) {
            log.error("Failed to persist audit event to MongoDB", e);
            throw new RuntimeException("Failed to persist audit event", e);
        }
    }
}

