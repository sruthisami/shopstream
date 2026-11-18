package com.shopstream.userservice.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}