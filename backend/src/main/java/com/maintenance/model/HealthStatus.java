package com.maintenance.model;

public enum HealthStatus {
    NORMAL(0),
    WARNING(1),
    CRITICAL(2);

    private final int severity;

    HealthStatus(int severity) {
        this.severity = severity;
    }

    public boolean worseThan(HealthStatus other) {
        return this.severity > other.severity;
    }
}
