package com.maintenance.dto;

public record FailureRankDTO(
        String machineId,
        String machineName,
        long criticalCount
) {
}
