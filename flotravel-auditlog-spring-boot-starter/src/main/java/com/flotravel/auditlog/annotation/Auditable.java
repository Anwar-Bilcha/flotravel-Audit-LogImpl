package com.flotravel.auditlog.annotation;

import com.flotravel.auditlog.model.AuditAction;
import com.flotravel.auditlog.model.AuditResource;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods or classes for audit logging.
 * When applied to a method, it will be intercepted by AuditAspect.
 * When applied to a class, all public methods will be audited.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {

    /**
     * The action name to log. If not specified, the method name will be used.
     */
    String action() default "";

    /**
     * The resource type being audited.
     */
    String resource() default "";

    /**
     * Whether to log request body.
     */
    boolean logRequestBody() default true;

    /**
     * Whether to log response body.
     */
    boolean logResponseBody() default true;

    /**
     * Whether to log only on errors.
     */
    boolean logOnErrorOnly() default false;

    AuditAction actionEnum() default AuditAction.GET;

    AuditResource resourceEnum() default AuditResource.RESERVATION;
}

