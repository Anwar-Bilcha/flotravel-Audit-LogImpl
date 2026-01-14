package com.flotravel.auditlog.infrastructure.logging;

import com.flotravel.auditlog.domain.AuditEventEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

/**
 * ELK (Elasticsearch, Logstash, Kibana) audit event emitter.
 * Emits audit events as JSON logs using logstash-logback-encoder.
 */
@Slf4j
@RequiredArgsConstructor
public class ElkAuditEmitter {
    
    private static final String AUDIT_LOGGER = "AUDIT";
    private final ObjectMapper objectMapper;
    
    public ElkAuditEmitter() {
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Emit an audit event as a JSON log entry.
     *
     * @param auditEvent the audit event to emit
     */
    public void emit(AuditEventEntity auditEvent) {
        try {
            // Set correlation ID in MDC for log correlation
            if (auditEvent.getTraceId() != null) {
                MDC.put("traceId", auditEvent.getTraceId());
            }
            
            // Convert audit event to JSON
            String jsonEvent = objectMapper.writeValueAsString(auditEvent);
            
            // Log using a dedicated logger (configured in logback-spring.xml)
            org.slf4j.Logger auditLogger = org.slf4j.LoggerFactory.getLogger(AUDIT_LOGGER);
            auditLogger.info(jsonEvent);
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize audit event to JSON", e);
        } finally {
            MDC.clear();
        }
    }
}

