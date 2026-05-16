package com.maintenance.dto;

public record TicketCreateRequest(
        String machineId,
        String technicianName,
        String technicianId,
        String technicianMobile
) {
}
