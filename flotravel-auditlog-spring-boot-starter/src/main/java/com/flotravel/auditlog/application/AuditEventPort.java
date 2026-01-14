package com.flotravel.auditlog.application;

import com.flotravel.auditlog.domain.AuditEventEntity;

/**
 * Port interface for persisting audit events.
 * This follows the hexagonal architecture pattern.
 */
public interface AuditEventPort {
    
    /**
     * Save an audit event.
     *
     * @param auditEvent the audit event to save
     */
    void save(AuditEventEntity auditEvent);
}

