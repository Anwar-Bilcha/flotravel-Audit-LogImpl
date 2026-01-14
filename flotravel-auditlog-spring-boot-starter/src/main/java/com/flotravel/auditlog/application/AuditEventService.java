package com.flotravel.auditlog.application;

import com.flotravel.auditlog.config.AuditProperties;
import com.flotravel.auditlog.domain.AuditEventEntity;
import com.flotravel.auditlog.infrastructure.logging.ElkAuditEmitter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * Service for handling audit events.
 * Orchestrates the persistence of audit events through the port and ELK logging.
 */
@Slf4j
@RequiredArgsConstructor
public class AuditEventService {
    
    private final AuditEventPort auditEventPort;
    private final AuditProperties auditProperties;
    private final Optional<ElkAuditEmitter> elkAuditEmitter;
    
    /**
     * Process and save an audit event.
     *
     * @param auditEvent the audit event to process
     */
    public void processAuditEvent(AuditEventEntity auditEvent) {
        // Emit to ELK if enabled
        if (auditProperties.isElkEnabled() && elkAuditEmitter.isPresent()) {
            try {
                elkAuditEmitter.get().emit(auditEvent);
            } catch (Exception e) {
                log.error("Failed to emit audit event to ELK", e);
            }
        }
        
        // Save to MongoDB if enabled
        if (auditProperties.isMongoEnabled()) {
            try {
                auditEventPort.save(auditEvent);
                log.debug("Audit event saved successfully: {}", auditEvent.getId());
            } catch (Exception e) {
                log.error("Failed to save audit event", e);
                // In production, you might want to send to a dead letter queue
            }
        }
    }
}

