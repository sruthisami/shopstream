package com.shopstream.userservice.dto;

import com.shopstream.userservice.model.Role;
import com.shopstream.userservice.model.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        @Schema(format = "email") String email,
        String fullName,
        Role role,
        Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getCreatedAt());
    }
}
