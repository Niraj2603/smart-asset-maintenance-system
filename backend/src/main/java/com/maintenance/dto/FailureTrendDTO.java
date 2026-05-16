package com.maintenance.dto;

public record FailureTrendDTO(
        String machineId,
        String machineName,
        long criticalCount,
        long warningCount
) {
}
