package com.flotravel.auditlog.infrastructure.mongo;

import com.flotravel.auditlog.domain.AuditEventEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * MongoDB repository for audit events.
 */
@Repository
public interface AuditEventRepository extends MongoRepository<AuditEventEntity, String> {
}

