package com.shopstream.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Schema(format = "email", example = "asha@example.com")
        @NotBlank @Email @Size(max = 254) String email,
        @Schema(format = "password")
        @NotBlank @Size(min = 8, max = 72) String password,
        @Schema(example = "Asha Rao")
        @NotBlank @Size(max = 100) String fullName) {

    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + "]";
    }
}
