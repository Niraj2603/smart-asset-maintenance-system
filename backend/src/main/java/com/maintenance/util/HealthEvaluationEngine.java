package com.maintenance.util;

import com.maintenance.dto.ReadingItemRequest;
import com.maintenance.exception.BadRequestException;
import com.maintenance.model.HealthStatus;
import java.math.BigDecimal;
import java.util.List;

public final class HealthEvaluationEngine {

    private HealthEvaluationEngine() {
    }

    public static HealthStatus evaluate(String machineId, List<ReadingItemRequest> readings) {
        if (machineId == null || machineId.isBlank()) {
            throw new BadRequestException("machineId is required.");
        }
        if (readings == null || readings.isEmpty()) {
            throw new BadRequestException("At least one reading is required.");
        }

        HealthStatus worst = HealthStatus.NORMAL;
        for (ReadingItemRequest reading : readings) {
            HealthStatus current = evaluateParameter(machineId, reading);
            if (current.worseThan(worst)) {
                worst = current;
            }
        }
        return worst;
    }

    private static HealthStatus evaluateParameter(String machineId, ReadingItemRequest reading) {
        if (reading == null || reading.parameterName() == null || reading.parameterName().isBlank()) {
            throw new BadRequestException("parameterName is required.");
        }
        if (reading.parameterValue() == null) {
            throw new BadRequestException("parameterValue is required.");
        }

        double value = reading.parameterValue().doubleValue();
        String parameter = normalize(reading.parameterName());

        return switch (machineId) {
            case "M001" -> evaluateAirCompressor(parameter, value);
            case "M002" -> evaluateConveyorBeltMotor(parameter, value);
            case "M003" -> evaluateCoolingTower(parameter, value);
            case "M004" -> evaluateHydraulicPump(parameter, value);
            case "M005" -> evaluateGenerator(parameter, value);
            default -> throw new BadRequestException("Unknown machine for health evaluation: " + machineId);
        };
    }

    private static HealthStatus evaluateAirCompressor(String parameter, double value) {
        return switch (parameter) {
            case "temperature" -> lessThanNormalWarningCritical(value, 70, 85);
            case "pressure" -> {
                if (value > 9) {
                    yield HealthStatus.CRITICAL;
                }
                if (between(value, 6, 8)) {
                    yield HealthStatus.NORMAL;
                }
                yield HealthStatus.WARNING;
            }
            case "vibration" -> lessThanNormalWarningCritical(value, 3, 5);
            default -> unknownParameter("M001", parameter);
        };
    }

    private static HealthStatus evaluateConveyorBeltMotor(String parameter, double value) {
        return switch (parameter) {
            case "rpm" -> {
                if (value < 1200 || value > 1600) {
                    yield HealthStatus.CRITICAL;
                }
                if (between(value, 1400, 1500)) {
                    yield HealthStatus.NORMAL;
                }
                yield HealthStatus.WARNING;
            }
            case "current" -> lessThanNormalWarningCritical(value, 15, 18);
            case "vibration" -> lessThanNormalWarningCritical(value, 2, 4);
            default -> unknownParameter("M002", parameter);
        };
    }

    private static HealthStatus evaluateCoolingTower(String parameter, double value) {
        return switch (parameter) {
            case "temperature" -> lessThanNormalWarningCritical(value, 35, 45);
            case "humidity" -> {
                if (value > 85) {
                    yield HealthStatus.CRITICAL;
                }
                if (between(value, 40, 70)) {
                    yield HealthStatus.NORMAL;
                }
                yield HealthStatus.WARNING;
            }
            default -> unknownParameter("M003", parameter);
        };
    }

    private static HealthStatus evaluateHydraulicPump(String parameter, double value) {
        return switch (parameter) {
            case "pressure" -> {
                if (value > 220) {
                    yield HealthStatus.CRITICAL;
                }
                if (between(value, 150, 200)) {
                    yield HealthStatus.NORMAL;
                }
                yield HealthStatus.WARNING;
            }
            case "temperature" -> lessThanNormalWarningCritical(value, 60, 75);
            case "flow rate" -> {
                if (value < 30 || value > 70) {
                    yield HealthStatus.CRITICAL;
                }
                if (between(value, 40, 60)) {
                    yield HealthStatus.NORMAL;
                }
                yield HealthStatus.WARNING;
            }
            default -> unknownParameter("M004", parameter);
        };
    }

    private static HealthStatus evaluateGenerator(String parameter, double value) {
        return switch (parameter) {
            case "voltage" -> {
                if (value < 200 || value > 260) {
                    yield HealthStatus.CRITICAL;
                }
                if (between(value, 220, 240)) {
                    yield HealthStatus.NORMAL;
                }
                yield HealthStatus.WARNING;
            }
            case "current" -> lessThanNormalWarningCritical(value, 50, 60);
            case "temperature" -> lessThanNormalWarningCritical(value, 80, 95);
            default -> unknownParameter("M005", parameter);
        };
    }

    private static HealthStatus lessThanNormalWarningCritical(double value, double normalUpperExclusive, double warningUpperInclusive) {
        if (value < normalUpperExclusive) {
            return HealthStatus.NORMAL;
        }
        if (value <= warningUpperInclusive) {
            return HealthStatus.WARNING;
        }
        return HealthStatus.CRITICAL;
    }

    private static boolean between(double value, double minInclusive, double maxInclusive) {
        return value >= minInclusive && value <= maxInclusive;
    }

    private static HealthStatus unknownParameter(String machineId, String parameter) {
        throw new BadRequestException("Unknown parameter '" + parameter + "' for machine " + machineId + ".");
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase();
    }

    public static ReadingItemRequest reading(String parameterName, double parameterValue, String unit) {
        return new ReadingItemRequest(parameterName, BigDecimal.valueOf(parameterValue), unit);
    }
}
