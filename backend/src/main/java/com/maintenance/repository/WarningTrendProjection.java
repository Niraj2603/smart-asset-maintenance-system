package com.maintenance.repository;

public interface WarningTrendProjection {
    String getMachineId();

    String getMachineName();

    Long getCriticalCount();

    Long getWarningCount();
}
