package com.ksantoki.gatewayservice.dto;

import java.math.BigDecimal;

public record MedicineDto(
        Integer medicineId,
        String medicineName,
        String medicineCompany,
        String medicineType,
        BigDecimal medicineCost,
        String medicineDescription
) {
}
