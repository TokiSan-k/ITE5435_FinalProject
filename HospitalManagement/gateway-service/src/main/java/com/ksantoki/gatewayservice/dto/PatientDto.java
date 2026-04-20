package com.ksantoki.gatewayservice.dto;

import java.time.LocalDate;

public record PatientDto(
        Integer patientId,
        Integer userId,
        String fullName,
        String mobile,
        LocalDate dob,
        String address
) {
}
