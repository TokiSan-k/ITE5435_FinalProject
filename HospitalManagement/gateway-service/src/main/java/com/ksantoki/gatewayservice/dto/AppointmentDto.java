package com.ksantoki.gatewayservice.dto;

import java.time.LocalDateTime;

public record AppointmentDto(
        Integer appointmentId,
        Integer patientId,
        Integer doctorId,
        LocalDateTime appointmentDate,
        String appointmentType,
        String appointmentNumber,
        String description,
        String status
) {
}
