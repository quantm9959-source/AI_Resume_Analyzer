package com.resumeanalyzer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String jwtSecret,
        long jwtAccessMinutes,
        long jwtRefreshDays,
        String aiServiceUrl,
        String corsAllowedOrigins,
        String adminEmail,
        String adminPassword,
        String googleClientId
) {
}

