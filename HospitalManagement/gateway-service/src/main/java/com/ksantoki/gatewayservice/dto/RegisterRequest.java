package com.ksantoki.gatewayservice.dto;

public record RegisterRequest(
        String username,
        String password,
        String email,
        String fullName,
        String mobile,
        String dob,
        String address
) {
}
