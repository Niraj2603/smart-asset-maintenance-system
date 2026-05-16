package com.maintenance.dto;

import java.math.BigDecimal;

public record ReadingItemRequest(
        String parameterName,
        BigDecimal parameterValue,
        String unit
) {
}
