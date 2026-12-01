package com.campusfind.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class ProdDatasourceValidator {

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @PostConstruct
    public void validateDatasourceUrl() {
        if (datasourceUrl == null || datasourceUrl.isBlank()) {
            throw new IllegalStateException("DB_URL is required in production.");
        }
        if (!datasourceUrl.startsWith("jdbc:postgresql://")) {
            throw new IllegalStateException("Invalid DB_URL scheme: must start with jdbc:postgresql://");
        }
        if (datasourceUrl.contains("@")) {
            throw new IllegalStateException("Invalid DB_URL: must not contain embedded credentials (@). Set DB_USERNAME and DB_PASSWORD separately.");
        }
    }
}
