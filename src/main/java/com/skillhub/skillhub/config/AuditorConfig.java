package com.skillhub.skillhub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Configuration
public class AuditorConfig {

    @Bean
    public AuditorAware<Long> auditorProvider() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated()) {
                return Optional.empty();
            }
            Object principal = auth.getPrincipal();
            // In JwtAuthenticationFilter we set principal = userId (Long) or String userId
            if (principal instanceof Long) {
                return Optional.of((Long) principal);
            }
            try {
                return Optional.of(Long.parseLong(String.valueOf(principal)));
            } catch (Exception ex) {
                return Optional.empty();
            }
        };
    }
}
