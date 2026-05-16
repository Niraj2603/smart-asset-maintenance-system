package com.maintenance.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.maintenance.exception.BadRequestException;
import com.maintenance.model.HealthStatus;
import java.util.List;
import org.junit.jupiter.api.Test;

class HealthEvaluationEngineTest {

    @Test
    void evaluatesAirCompressorCriticalWhenAnyReadingIsCritical() {
        HealthStatus status = HealthEvaluationEngine.evaluate("M001", List.of(
                HealthEvaluationEngine.reading("Temperature", 90, "°C"),
                HealthEvaluationEngine.reading("Pressure", 10, "bar"),
                HealthEvaluationEngine.reading("Vibration", 6, "mm/s")
        ));

        assertEquals(HealthStatus.CRITICAL, status);
    }

    @Test
    void worstStatusWinsAcrossBatch() {
        HealthStatus status = HealthEvaluationEngine.evaluate("M002", List.of(
                HealthEvaluationEngine.reading("RPM", 1450, "RPM"),
                HealthEvaluationEngine.reading("Current", 16, "A"),
                HealthEvaluationEngine.reading("Vibration", 5, "mm/s")
        ));

        assertEquals(HealthStatus.CRITICAL, status);
    }

    @Test
    void evaluatesGeneratorWarningBetweenNormalAndCriticalBands() {
        HealthStatus status = HealthEvaluationEngine.evaluate("M005", List.of(
                HealthEvaluationEngine.reading("Voltage", 250, "V"),
                HealthEvaluationEngine.reading("Current", 40, "A"),
                HealthEvaluationEngine.reading("Temperature", 70, "°C")
        ));

        assertEquals(HealthStatus.WARNING, status);
    }

    @Test
    void rejectsUnknownParameterForMachine() {
        assertThrows(BadRequestException.class, () -> HealthEvaluationEngine.evaluate("M003", List.of(
                HealthEvaluationEngine.reading("Pressure", 1, "bar")
        )));
    }
}
