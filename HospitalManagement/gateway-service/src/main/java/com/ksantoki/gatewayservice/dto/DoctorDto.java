package com.ksantoki.gatewayservice.dto;

public record DoctorDto(
        Integer doctorId,
        Integer userId,
        Integer hospitalId,
        String fullName,
        String specialization,
        String mobile
) {
}
