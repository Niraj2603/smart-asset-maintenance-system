package com.maintenance.dto;

import com.maintenance.model.PredictionReason;

public record MaintenancePredictionDTO(
        String machineId,
        String machineName,
        PredictionReason reason,
        Long daysSinceLastMaintenance,
        long recentWarningCount
) {
}
