package com.shopstream.gatewayservice.security;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "shopstream.security")
public record GatewaySecurityProperties(
        @NotBlank(message = "JWT_PUBLIC_KEY_FILE is not set. Set it to the path of the PEM public key file.")
        String publicKeyFile,
        @NotBlank String issuer,
        @NotBlank String audience) {
}
