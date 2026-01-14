package com.flotravel.auditlog.interfaces.web;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Web configuration for audit logging.
 * Registers the audit request filter.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig {
    
    private final AuditRequestFilter auditRequestFilter;
    
    @Bean
    public FilterRegistrationBean<AuditRequestFilter> auditRequestFilterRegistration() {
        FilterRegistrationBean<AuditRequestFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(auditRequestFilter);
        registration.addUrlPatterns("/*");
        registration.setName("auditRequestFilter");
        registration.setOrder(1);
        return registration;
    }
}

