package com.ksantoki.identityservice.dto;

public record AuthResponse(
        Integer userId,
        String username,
        String role,
        String message
) {
}
