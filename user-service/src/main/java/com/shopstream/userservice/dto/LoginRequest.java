package com.shopstream.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @Schema(format = "email", example = "asha@example.com")
        @NotBlank @Email @Size(max = 254) String email,
        @Schema(format = "password")
        @NotBlank @Size(max = 72) String password) {

    @Override
    public String toString() {
        return "LoginRequest[email=" + email + "]";
    }
}
