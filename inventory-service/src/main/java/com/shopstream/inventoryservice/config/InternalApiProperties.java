package com.shopstream.inventoryservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The shared key that service-to-service calls carry in the X-Internal-Key header. */
@ConfigurationProperties(prefix = "app.internal")
public record InternalApiProperties(String apiKey) {

    public static final int MIN_LENGTH = 32;

    public InternalApiProperties {
        if (apiKey == null || apiKey.isBlank() || apiKey.startsWith("${")) {
            throw new IllegalStateException("INTERNAL_API_KEY is not set (app.internal.api-key)");
        }
        if (apiKey.length() < MIN_LENGTH) {
            throw new IllegalStateException("INTERNAL_API_KEY must be at least " + MIN_LENGTH + " characters");
        }
    }
}
