package com.flotravel.auditlog.interfaces.web;

import com.flotravel.auditlog.application.AuditEventService;
import com.flotravel.auditlog.config.AuditProperties;
import com.flotravel.auditlog.domain.AuditEventEntity;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Servlet filter to audit HTTP requests and responses.
 * Captures request/response details for audit logging.
 */
@Slf4j
@RequiredArgsConstructor
public class AuditRequestFilter extends OncePerRequestFilter {

    private final AuditEventService auditEventService;
    private final AuditProperties auditProperties;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        if (!auditProperties.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        // Skip audit for excluded paths
        if (isExcludedPath(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            try {
                AuditEventEntity auditEvent = buildAuditEvent(
                        wrappedRequest, wrappedResponse, duration, correlationId
                );
                auditEventService.processAuditEvent(auditEvent);
            } catch (Exception e) {
                log.error("Failed to create audit event in filter", e);
            } finally {
                wrappedResponse.copyBodyToResponse();
                MDC.clear();
            }
        }
    }

    private boolean isExcludedPath(String path) {
        if (auditProperties.getExcludedPaths() == null) {
            return false;
        }
        return auditProperties.getExcludedPaths().stream()
                .anyMatch(path::startsWith);
    }

    private AuditEventEntity buildAuditEvent(
            ContentCachingRequestWrapper request,
            ContentCachingResponseWrapper response,
            long duration,
            String correlationId
    ) {
        Map<String, Object> requestBody = null;
        Map<String, Object> responseBody = null;

        if (auditProperties.isLogRequestBody() && request.getContentLength() > 0) {
            byte[] content = request.getContentAsByteArray();
            if (content.length > 0) {
                requestBody = new HashMap<>();
                requestBody.put("body", new String(content));
            }
        }

        if (auditProperties.isLogResponseBody() && response.getContentSize() > 0) {
            byte[] content = response.getContentAsByteArray();
            if (content.length > 0) {
                responseBody = new HashMap<>();
                responseBody.put("body", new String(content));
            }
        }

        return AuditEventEntity.builder()
                .id(UUID.randomUUID().toString())
                .eventTimeUtc(Instant.now())
                .createdAtUtc(Instant.now())
                .action("HTTP_REQUEST")
                .channel("MONGO")
                .message("Success")
                .actorUserId(request.getHeader("X-User-Id"))
                .actorRoleId(request.getHeader("X-Role-Id"))
                .actorDisplayName(request.getHeader("X-User-Name"))
                .entityType("HttpRequest")
                .entityId(null) // populate if you can extract an ID from args
                .ipAddress(getClientIpAddress(request))
                .userAgent(request.getHeader("User-Agent"))
                .traceId(correlationId)
                .metadata(Map.of(
                        "endpoint", request.getRequestURI(),
                        "method", request.getMethod(),
                        "requestBody", requestBody,
                        "responseBody", responseBody,
                        "statusCode", response.getStatus(),
                        "durationMs", duration
                ))
                .build();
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
