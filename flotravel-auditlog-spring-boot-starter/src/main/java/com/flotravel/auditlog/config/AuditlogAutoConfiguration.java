// package com.flotravel.auditlog.config;

// import com.flotravel.auditlog.application.AuditEventPort;
// import com.flotravel.auditlog.application.AuditEventService;
// import com.flotravel.auditlog.infrastructure.logging.ElkAuditEmitter;
// import com.flotravel.auditlog.infrastructure.mongo.AuditEventRepository;
// import com.flotravel.auditlog.infrastructure.mongo.MongoAuditEventAdapter;
// import com.flotravel.auditlog.interfaces.aop.AuditAspect;
// import com.flotravel.auditlog.interfaces.web.AuditRequestFilter;
// import com.flotravel.auditlog.interfaces.web.WebConfig;
// import com.fasterxml.jackson.databind.ObjectMapper;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.boot.autoconfigure.AutoConfiguration;
// import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
// import org.springframework.boot.context.properties.EnableConfigurationProperties;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.ComponentScan;
// import org.springframework.context.annotation.Primary;
// import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

// import java.util.Optional;

// /**
//  * Auto-configuration class for Flotravel Audit Log starter.
//  * Automatically configures all audit logging components when the starter is included.
//  */
// @Slf4j
// @AutoConfiguration
// @EnableConfigurationProperties(AuditProperties.class)
// @ConditionalOnProperty(prefix = "flotravel.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
// @ComponentScan(basePackages = "com.flotravel.auditlog")
// @EnableMongoRepositories(basePackages = "com.flotravel.auditlog.infrastructure.mongo")
// public class AuditlogAutoConfiguration {
    
//     @Bean
//     public ObjectMapper objectMapper() {
//         return new ObjectMapper();
//     }
    
//     @Bean
//     @ConditionalOnProperty(prefix = "flotravel.audit", name = "mongo-enabled", havingValue = "true", matchIfMissing = true)
//     public AuditEventPort auditEventPort(MongoAuditEventAdapter mongoAdapter) {
//         log.info("MongoDB audit event adapter enabled");
//         return mongoAdapter;
//     }
    
//     @Bean
//     @Primary
//     public AuditEventService auditEventService(
//             AuditEventPort auditEventPort,
//             AuditProperties auditProperties,
//             Optional<ElkAuditEmitter> elkAuditEmitter
//     ) {
//         return new AuditEventService(auditEventPort, auditProperties, elkAuditEmitter);
//     }
    
//     // @Bean
//     // @ConditionalOnProperty(prefix = "flotravel.audit", name = "elk-enabled", havingValue = "true", matchIfMissing = true)
//     // public ElkAuditEmitter elkAuditEmitter(ObjectMapper objectMapper) {
//     //     log.info("ELK audit emitter enabled");
//     //     return new ElkAuditEmitter(objectMapper);
//     // }
    
// @Bean @ConditionalOnProperty(prefix = "flotravel.audit", name = "mongo-enabled", havingValue = "true", matchIfMissing = true) public MongoAuditEventAdapter mongoAuditEventAdapter(AuditEventRepository repository) { log.info("MongoDB audit event adapter enabled"); return new MongoAuditEventAdapter(repository); }

//     @Bean
//     public AuditAspect auditAspect(AuditEventService auditEventService, AuditProperties auditProperties) {
//         return new AuditAspect(auditEventService, auditProperties);
//     }
    
//     @Bean
//     public AuditRequestFilter auditRequestFilter(AuditEventService auditEventService, AuditProperties auditProperties) {
//         return new AuditRequestFilter(auditEventService, auditProperties);
//     }
    
//     @Bean
//     public WebConfig webConfig(AuditRequestFilter auditRequestFilter) {
//         return new WebConfig(auditRequestFilter);
//     }
// }



package com.flotravel.auditlog.config;

import com.flotravel.auditlog.application.AuditEventService;
import com.flotravel.auditlog.infrastructure.logging.ElkAuditEmitter;
import com.flotravel.auditlog.infrastructure.mongo.AuditEventRepository;
import com.flotravel.auditlog.infrastructure.mongo.MongoAuditEventAdapter;
import com.flotravel.auditlog.interfaces.aop.AuditAspect;
import com.flotravel.auditlog.interfaces.web.AuditRequestFilter;
import com.flotravel.auditlog.interfaces.web.WebConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.util.Optional;

/**
 * Auto-configuration class for Flotravel Audit Log starter.
 * Automatically configures all audit logging components when the starter is included.
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(AuditProperties.class)
@ConditionalOnProperty(prefix = "flotravel.audit", name = "enabled", havingValue = "true", matchIfMissing = true)
@ComponentScan(basePackages = "com.flotravel.auditlog")
@EnableMongoRepositories(basePackages = "com.flotravel.auditlog.infrastructure.mongo")
public class AuditlogAutoConfiguration {

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    @ConditionalOnProperty(prefix = "flotravel.audit", name = "mongo-enabled", havingValue = "true", matchIfMissing = true)
    public MongoAuditEventAdapter mongoAuditEventAdapter(AuditEventRepository repository) {
        log.info("MongoDB audit event adapter enabled");
        return new MongoAuditEventAdapter(repository);
    }

    @Bean
    @Primary
    public AuditEventService auditEventService(
            MongoAuditEventAdapter mongoAuditEventAdapter,
            AuditProperties auditProperties,
            Optional<ElkAuditEmitter> elkAuditEmitter
    ) {
        return new AuditEventService(mongoAuditEventAdapter, auditProperties, elkAuditEmitter);
    }

    @Bean
    @ConditionalOnProperty(prefix = "flotravel.audit", name = "elk-enabled", havingValue = "true", matchIfMissing = true)
    public ElkAuditEmitter elkAuditEmitter(ObjectMapper objectMapper) {
        log.info("ELK audit emitter enabled");
        return new ElkAuditEmitter(objectMapper);
    }

    @Bean
    public AuditAspect auditAspect(AuditEventService auditEventService, AuditProperties auditProperties) {
        return new AuditAspect(auditEventService, auditProperties);
    }

    @Bean
    public AuditRequestFilter auditRequestFilter(AuditEventService auditEventService, AuditProperties auditProperties) {
        return new AuditRequestFilter(auditEventService, auditProperties);
    }

    @Bean
    public WebConfig webConfig(AuditRequestFilter auditRequestFilter) {
        return new WebConfig(auditRequestFilter);
    }
}
