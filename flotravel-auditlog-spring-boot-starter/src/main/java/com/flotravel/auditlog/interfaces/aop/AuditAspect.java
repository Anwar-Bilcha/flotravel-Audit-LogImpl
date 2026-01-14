package com.flotravel.auditlog.interfaces.aop;

import com.flotravel.auditlog.annotation.Auditable;
import com.flotravel.auditlog.application.AuditEventService;
import com.flotravel.auditlog.config.AuditProperties;
import com.flotravel.auditlog.domain.AuditEventEntity;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.*;

/**
 * AOP aspect to intercept methods annotated with @Auditable.
 * Captures method execution details and creates audit events.
 */
@Slf4j
@Aspect
@Order(1)
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditEventService auditEventService;
    private final AuditProperties auditProperties;

    @Around("@annotation(com.flotravel.auditlog.annotation.Auditable) || @within(com.flotravel.auditlog.annotation.Auditable)")
    public Object auditMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        // Skip auditing if globally disabled
        if (!auditProperties.isEnabled()) {
            return joinPoint.proceed();
        }

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        // Skip excluded paths
        if (request != null) {
            String uri = request.getRequestURI();
            if (auditProperties.getExcludedPaths().stream().anyMatch(uri::startsWith)) {
                return joinPoint.proceed();
            }
        }

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Auditable auditable = method.getAnnotation(Auditable.class);

        // If method doesn't have annotation, check class level
        if (auditable == null) {
            auditable = joinPoint.getTarget().getClass().getAnnotation(Auditable.class);
        }

        if (auditable == null) {
            return joinPoint.proceed();
        }

        long startTime = System.currentTimeMillis();
        String correlationId = UUID.randomUUID().toString();
        Object result = null;
        Exception exception = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            if (!auditable.logOnErrorOnly() || exception != null) {
                try {
                    AuditEventEntity auditEvent = buildAuditEvent(
                            joinPoint, method, auditable, result, exception,
                            startTime, correlationId, request
                    );
                    auditEventService.processAuditEvent(auditEvent);
                } catch (Exception e) {
                    log.error("Failed to create audit event", e);
                }
            }
        }
    }

    private AuditEventEntity buildAuditEvent(
            ProceedingJoinPoint joinPoint,
            Method method,
            Auditable auditable,
            Object result,
            Exception exception,
            long startTime,
            String correlationId,
            HttpServletRequest request
    ) {
        String action = auditable.action().isEmpty() ? method.getName() : auditable.action();
        String resource = auditable.resource().isEmpty()
                ? joinPoint.getTarget().getClass().getSimpleName()
                : auditable.resource();

        Map<String, Object> requestBody = null;
        Map<String, Object> responseBody = null;

        boolean logRequestBody = auditable.logRequestBody() || auditProperties.isLogRequestBody();
        boolean logResponseBody = auditable.logResponseBody() || auditProperties.isLogResponseBody();

        if (logRequestBody && joinPoint.getArgs().length > 0) {
            requestBody = extractRequestBody(joinPoint.getArgs());
        }

        if (logResponseBody && result != null) {
            responseBody = extractResponseBody(result);
        }

        long duration = System.currentTimeMillis() - startTime;

        return AuditEventEntity.builder()
                .id(UUID.randomUUID().toString())
                .eventTimeUtc(Instant.now())
                .createdAtUtc(Instant.now())
                .action(action)
                .channel("MONGO")
                .message(exception != null ? exception.getMessage() : "Success")
                .actorUserId(request != null ? request.getHeader("X-User-Id") : null)
                .actorRoleId(request != null ? request.getHeader("X-Role-Id") : null)
                .actorDisplayName(request != null ? request.getHeader("X-User-Name") : null)
                .entityType(resource)
                .entityId(null) // TODO: extract from args if available
                .reservationId(null) // TODO: extract from args if available
                .creditRequestId(null)
                .ipAddress(request != null ? getClientIpAddress(request) : "N/A")
                .userAgent(request != null ? request.getHeader("User-Agent") : "N/A")
                .traceId(correlationId)
                .metadata(buildMetadata(request, method, requestBody, responseBody, duration))
                .build();
    }

    private Map<String, Object> buildMetadata(HttpServletRequest request,
                                              Method method,
                                              Map<String, Object> requestBody,
                                              Map<String, Object> responseBody,
                                              long duration) {
        Map<String, Object> metadata = new HashMap<>();
        if (requestBody != null) metadata.put("requestBody", requestBody);
        if (responseBody != null) metadata.put("responseBody", responseBody);
        metadata.put("durationMs", duration);
        metadata.put("method", request != null ? request.getMethod() : "N/A");
        metadata.put("endpoint", request != null ? request.getRequestURI() : method.getName());
        return metadata;
    }

    private Map<String, Object> extractRequestBody(Object[] args) {
        Map<String, Object> body = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            if (args[i] != null && !isPrimitiveOrString(args[i])) {
                body.put("arg" + i, args[i]);
            }
        }
        return body.isEmpty() ? null : body;
    }

    private Map<String, Object> extractResponseBody(Object result) {
        Map<String, Object> body = new HashMap<>();
        if (result != null && !isPrimitiveOrString(result)) {
            body.put("result", result);
        }
        return body.isEmpty() ? null : body;
    }

    private boolean isPrimitiveOrString(Object obj) {
        return obj instanceof String ||
               obj instanceof Number ||
               obj instanceof Boolean ||
               obj instanceof Character;
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
