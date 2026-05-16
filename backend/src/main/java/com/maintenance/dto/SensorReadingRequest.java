package com.maintenance.dto;

import java.util.List;

public record SensorReadingRequest(
        String machineId,
        List<ReadingItemRequest> readings
) {
}
