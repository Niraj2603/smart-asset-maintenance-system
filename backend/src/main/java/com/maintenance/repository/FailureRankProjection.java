package com.maintenance.repository;

public interface FailureRankProjection {
    String getMachineId();

    String getMachineName();

    Long getCriticalCount();
}
