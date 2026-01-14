package com.flotravel.auditlog.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;


@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "audit_event")
public class AuditEventEntity {

    @Id
    private String id;

    private Instant eventTimeUtc;
    private Instant createdAtUtc;

    private String action;
    private String channel;
    private String nonIataAccountId;
    private String message;

    private String actorUserId;
    private String actorUserType;
    private String actorRoleId;
    private String actorDisplayName;

    private String entityType;
    private String entityId;
    private String reservationId;
    private String creditRequestId;
    private String staffUserId;
    private String roleId;

    private BigDecimal amount;
    private String currency;

    private String ipAddress;
    private String userAgent;
    private String browser;
    private String os;
    private String deviceType;
    private String country;
    private String city;
    private String sessionId;
    private String requestId;
    private String traceId;
    private String screen;

    private Map<String, Object> metadata = new HashMap<>();
    private Map<String, Object> previousState = new HashMap<>();
    private Map<String, Object> newState = new HashMap<>();
}