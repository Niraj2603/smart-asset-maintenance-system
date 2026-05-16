package com.maintenance.service;

import com.maintenance.dto.FailureRankDTO;
import com.maintenance.dto.FailureTrendDTO;
import com.maintenance.dto.MaintenancePredictionDTO;
import com.maintenance.exception.BadRequestException;
import com.maintenance.model.HealthStatus;
import com.maintenance.model.Machine;
import com.maintenance.model.MaintenanceTicket;
import com.maintenance.model.PredictionReason;
import com.maintenance.model.TicketStatus;
import com.maintenance.repository.MachineRepository;
import com.maintenance.repository.MaintenanceTicketRepository;
import com.maintenance.repository.WarningLogRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final MachineRepository machineRepository;
    private final WarningLogRepository warningLogRepository;
    private final MaintenanceTicketRepository ticketRepository;

    @Transactional(readOnly = true)
    public List<FailureTrendDTO> getFailureTrends(String period) {
        LocalDateTime since = switch ((period == null ? "WEEK" : period).toUpperCase()) {
            case "WEEK" -> LocalDateTime.now().minusDays(7);
            case "MONTH" -> LocalDateTime.now().minusDays(30);
            default -> throw new BadRequestException("period must be WEEK or MONTH.");
        };

        return warningLogRepository.findFailureTrendsSince(since)
                .stream()
                .map(row -> new FailureTrendDTO(
                        row.getMachineId(),
                        row.getMachineName(),
                        safeLong(row.getCriticalCount()),
                        safeLong(row.getWarningCount())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FailureRankDTO> getFailureRank() {
        return warningLogRepository.findFailureRank()
                .stream()
                .map(row -> new FailureRankDTO(
                        row.getMachineId(),
                        row.getMachineName(),
                        safeLong(row.getCriticalCount())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MaintenancePredictionDTO> getMaintenancePredictions() {
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);

        return machineRepository.findAll(Sort.by("id"))
                .stream()
                .map(machine -> predictionFor(machine, sevenDaysAgo))
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<MaintenancePredictionDTO> predictionFor(Machine machine, LocalDateTime sevenDaysAgo) {
        Optional<MaintenanceTicket> lastClosedTicket = ticketRepository
                .findFirstByMachine_IdAndStatusOrderByClosedAtDesc(machine.getId(), TicketStatus.CLOSED);

        Long daysSinceLastMaintenance = lastClosedTicket
                .filter(ticket -> ticket.getClosedAt() != null)
                .map(ticket -> ChronoUnit.DAYS.between(ticket.getClosedAt().toLocalDate(), LocalDate.now()))
                .orElse(null);

        boolean timeBased = daysSinceLastMaintenance == null || daysSinceLastMaintenance > 30;
        long recentWarningCount = warningLogRepository.countByMachine_IdAndHealthStatusAndLoggedAtAfter(
                machine.getId(),
                HealthStatus.WARNING,
                sevenDaysAgo
        );
        boolean readingBased = recentWarningCount >= 3;

        if (!timeBased && !readingBased) {
            return Optional.empty();
        }

        PredictionReason reason = resolveReason(timeBased, readingBased);
        return Optional.of(new MaintenancePredictionDTO(
                machine.getId(),
                machine.getName(),
                reason,
                daysSinceLastMaintenance,
                recentWarningCount
        ));
    }

    static PredictionReason resolveReason(boolean timeBased, boolean readingBased) {
        if (timeBased && readingBased) {
            return PredictionReason.BOTH;
        }
        if (timeBased) {
            return PredictionReason.TIME_BASED;
        }
        return PredictionReason.READING_BASED;
    }

    private long safeLong(Long value) {
        return value == null ? 0L : value;
    }
}
