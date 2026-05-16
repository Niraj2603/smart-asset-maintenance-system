package com.maintenance.dto;

import com.maintenance.model.TicketStatus;
import java.time.LocalDateTime;

public record MaintenanceTicketDTO(
        Long id,
        String machineId,
        String machineName,
        String technicianName,
        String technicianId,
        String technicianMobile,
        TicketStatus status,
        LocalDateTime openedAt,
        LocalDateTime closedAt,
        String notes
) {
}
