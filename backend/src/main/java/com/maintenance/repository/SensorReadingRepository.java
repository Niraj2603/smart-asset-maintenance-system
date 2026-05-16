package com.maintenance.repository;

import com.maintenance.model.SensorReading;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {
    List<SensorReading> findByMachine_IdAndRecordedAtAfterOrderByRecordedAtDesc(
            String machineId,
            LocalDateTime recordedAt
    );
}
