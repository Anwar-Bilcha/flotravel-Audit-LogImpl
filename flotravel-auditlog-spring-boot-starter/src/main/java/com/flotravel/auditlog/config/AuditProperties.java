package com.flotravel.auditlog.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration properties for audit logging.
 * Can be configured via application.yml or application.properties.
 */
@Data
@ConfigurationProperties(prefix = "flotravel.audit")
public class AuditProperties {
    
    /**
     * Enable or disable audit logging.
     */
    private boolean enabled = true;
    
    /**
     * Enable MongoDB persistence.
     */
    private boolean mongoEnabled = true;
    
    /**
     * Enable ELK logging.
     */
    private boolean elkEnabled = true;
    
    /**
     * Log request body.
     */
    private boolean logRequestBody = true;
    
    /**
     * Log response body.
     */
    private boolean logResponseBody = true;
    
    /**
     * List of paths to exclude from audit logging.
     */
    private List<String> excludedPaths = new ArrayList<>();
    
    /**
     * MongoDB collection name for audit events.
     */
    private String mongoCollection = "audit_events";
}

