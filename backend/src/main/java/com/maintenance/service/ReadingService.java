package com.maintenance.service;

import com.maintenance.dto.SensorReadingDTO;
import com.maintenance.dto.SensorReadingRequest;
import com.maintenance.exception.BadRequestException;
import com.maintenance.model.HealthStatus;
import com.maintenance.model.Machine;
import com.maintenance.model.SensorReading;
import com.maintenance.model.WarningLog;
import com.maintenance.repository.MachineRepository;
import com.maintenance.repository.SensorReadingRepository;
import com.maintenance.repository.WarningLogRepository;
import com.maintenance.util.HealthEvaluationEngine;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReadingService {

    private final MachineService machineService;
    private final MachineRepository machineRepository;
    private final SensorReadingRepository sensorReadingRepository;
    private final WarningLogRepository warningLogRepository;
    private final MachineUpdateService machineUpdateService;

    @Transactional
    public List<SensorReadingDTO> submitReadings(SensorReadingRequest request) {
        if (request == null) {
            throw new BadRequestException("Reading request is required.");
        }

        Machine machine = machineService.findMachine(request.machineId());
        if (machine.isUnderMaintenance()) {
            throw new BadRequestException("Machine is under maintenance. Readings blocked.");
        }

        HealthStatus evaluatedStatus = HealthEvaluationEngine.evaluate(machine.getId(), request.readings());

        List<SensorReading> readings = request.readings().stream()
                .map(item -> {
                    if (item.unit() == null || item.unit().isBlank()) {
                        throw new BadRequestException("unit is required.");
                    }
                    SensorReading reading = new SensorReading();
                    reading.setMachine(machine);
                    reading.setParameterName(item.parameterName().trim());
                    reading.setParameterValue(item.parameterValue());
                    reading.setUnit(item.unit().trim());
                    return reading;
                })
                .toList();

        List<SensorReading> saved = sensorReadingRepository.saveAll(readings);

        machine.setHealthStatus(evaluatedStatus);
        machineRepository.save(machine);

        if (evaluatedStatus == HealthStatus.WARNING || evaluatedStatus == HealthStatus.CRITICAL) {
            WarningLog log = new WarningLog();
            log.setMachine(machine);
            log.setHealthStatus(evaluatedStatus);
            warningLogRepository.save(log);
        }

        machineUpdateService.broadcastMachineUpdate();

        return saved.stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SensorReadingDTO> getRecentReadings(String machineId, int hours) {
        machineService.findMachine(machineId);
        int safeHours = hours <= 0 ? 1 : hours;
        LocalDateTime since = LocalDateTime.now().minusHours(safeHours);

        return sensorReadingRepository
                .findByMachine_IdAndRecordedAtAfterOrderByRecordedAtDesc(machineId, since)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private SensorReadingDTO toDto(SensorReading reading) {
        return new SensorReadingDTO(
                reading.getId(),
                reading.getMachine().getId(),
                reading.getParameterName(),
                reading.getParameterValue(),
                reading.getUnit(),
                reading.getRecordedAt()
        );
    }
}
