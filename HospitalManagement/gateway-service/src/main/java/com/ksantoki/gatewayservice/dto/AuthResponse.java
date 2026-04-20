package com.ksantoki.gatewayservice.dto;

public record AuthResponse(Integer userId, String username, String role, String message) {
}
