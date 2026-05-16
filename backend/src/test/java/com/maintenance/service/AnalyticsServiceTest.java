package com.maintenance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.maintenance.model.PredictionReason;
import org.junit.jupiter.api.Test;

class AnalyticsServiceTest {

    @Test
    void resolvesTimeBasedPredictionReason() {
        assertEquals(PredictionReason.TIME_BASED, AnalyticsService.resolveReason(true, false));
    }

    @Test
    void resolvesReadingBasedPredictionReason() {
        assertEquals(PredictionReason.READING_BASED, AnalyticsService.resolveReason(false, true));
    }

    @Test
    void resolvesCombinedPredictionReason() {
        assertEquals(PredictionReason.BOTH, AnalyticsService.resolveReason(true, true));
    }
}
