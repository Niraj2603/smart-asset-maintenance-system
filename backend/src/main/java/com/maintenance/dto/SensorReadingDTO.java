package com.maintenance.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SensorReadingDTO(
        Long id,
        String machineId,
        String parameterName,
        BigDecimal parameterValue,
        String unit,
        LocalDateTime recordedAt
) {
}
