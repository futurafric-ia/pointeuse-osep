package com.futurafric.pointeuse.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/**
 * Active l'audit JPA automatique et fournit l'auditeur courant.
 * Utilise un ThreadLocal pour propager l'acteur courant (utilisateur RH ou terminal ADMS).
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class AuditConfig {

    private static final ThreadLocal<String> CURRENT_AUDITOR = new ThreadLocal<>();

    public static void setCurrentAuditor(String auditor) {
        if (auditor == null || auditor.isBlank()) {
            CURRENT_AUDITOR.remove();
        } else {
            CURRENT_AUDITOR.set(auditor.trim());
        }
    }

    public static void clearCurrentAuditor() {
        CURRENT_AUDITOR.remove();
    }

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.ofNullable(CURRENT_AUDITOR.get()).or(() -> Optional.of("SYSTEM"));
    }
}

