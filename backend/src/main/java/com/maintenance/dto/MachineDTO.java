package com.maintenance.dto;

import com.maintenance.model.HealthStatus;
import java.time.LocalDate;

public record MachineDTO(
        String id,
        String name,
        String manufacturerName,
        String modelNumber,
        LocalDate purchaseDate,
        LocalDate warrantyExpiryDate,
        HealthStatus healthStatus,
        boolean isUnderMaintenance
) {
}
