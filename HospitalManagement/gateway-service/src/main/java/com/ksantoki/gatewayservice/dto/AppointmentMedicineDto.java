package com.ksantoki.gatewayservice.dto;

public record AppointmentMedicineDto(
        Integer id,
        Integer appointmentId,
        Integer medicineId,
        String dosage,
        String duration,
        String notes
) {
}
