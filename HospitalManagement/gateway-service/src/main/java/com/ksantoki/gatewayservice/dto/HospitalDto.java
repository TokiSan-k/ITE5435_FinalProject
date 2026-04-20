package com.ksantoki.gatewayservice.dto;

public record HospitalDto(
        Integer hospitalId,
        String hospitalName,
        String hospitalType,
        String hospitalAddress,
        String hospitalPlace,
        String hospitalDescription
) {
}
