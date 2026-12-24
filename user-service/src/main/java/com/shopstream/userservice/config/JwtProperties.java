package com.shopstream.userservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String privateKeyFile, String publicKeyFile, String issuer, String audience,
                            long expirationMinutes) {

    public JwtProperties {
        if (issuer == null || issuer.isBlank() || audience == null || audience.isBlank()) {
            throw new IllegalStateException("app.jwt.issuer and app.jwt.audience must be set");
        }
        if (expirationMinutes <= 0) {
            throw new IllegalStateException("app.jwt.expiration-minutes must be positive");
        }
    }
}
