package com.maintenance.service;

import com.maintenance.dto.MaintenanceTicketDTO;
import com.maintenance.dto.TicketCreateRequest;
import com.maintenance.dto.TicketStatusUpdateRequest;
import com.maintenance.exception.BadRequestException;
import com.maintenance.exception.ResourceNotFoundException;
import com.maintenance.model.Machine;
import com.maintenance.model.MaintenanceTicket;
import com.maintenance.model.TicketStatus;
import com.maintenance.repository.MachineRepository;
import com.maintenance.repository.MaintenanceTicketRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketService {

    private static final List<TicketStatus> ACTIVE_STATUSES = List.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS);

    private final MachineService machineService;
    private final MachineRepository machineRepository;
    private final MaintenanceTicketRepository ticketRepository;
    private final MachineUpdateService machineUpdateService;

    @Transactional
    public MaintenanceTicketDTO createTicket(TicketCreateRequest request) {
        validateCreateRequest(request);

        Machine machine = machineService.findMachine(request.machineId());
        if (ticketRepository.existsByMachine_IdAndStatusIn(machine.getId(), ACTIVE_STATUSES)) {
            throw new BadRequestException("Machine already has an active maintenance ticket.");
        }

        MaintenanceTicket ticket = new MaintenanceTicket();
        ticket.setMachine(machine);
        ticket.setTechnicianName(request.technicianName().trim());
        ticket.setTechnicianId(request.technicianId().trim());
        ticket.setTechnicianMobile(request.technicianMobile().trim());
        ticket.setStatus(TicketStatus.OPEN);

        machine.setUnderMaintenance(true);
        machineRepository.save(machine);

        MaintenanceTicket saved = ticketRepository.save(ticket);
        machineUpdateService.broadcastMachineUpdate();
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<MaintenanceTicketDTO> getAllTickets() {
        return ticketRepository.findAllByOrderByOpenedAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MaintenanceTicketDTO> getHistory() {
        return ticketRepository.findByStatusOrderByClosedAtDesc(TicketStatus.CLOSED)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MaintenanceTicketDTO> getActiveTickets() {
        return ticketRepository.findByStatusInOrderByOpenedAtDesc(ACTIVE_STATUSES)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public MaintenanceTicketDTO updateStatus(Long ticketId, TicketStatusUpdateRequest request) {
        if (request == null || request.status() == null) {
            throw new BadRequestException("status is required.");
        }

        MaintenanceTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found: " + ticketId));

        TicketStatus current = ticket.getStatus();
        TicketStatus next = request.status();
        if (current == TicketStatus.CLOSED && next != TicketStatus.CLOSED) {
            throw new BadRequestException("Closed tickets cannot be reopened.");
        }
        if (!next.isForwardFrom(current)) {
            throw new BadRequestException("Ticket status can only move forward.");
        }

        ticket.setStatus(next);
        if (next == TicketStatus.CLOSED && ticket.getClosedAt() == null) {
            ticket.setClosedAt(LocalDateTime.now());
            Machine machine = ticket.getMachine();
            machine.setUnderMaintenance(false);
            machineRepository.save(machine);
        }

        MaintenanceTicket saved = ticketRepository.save(ticket);
        machineUpdateService.broadcastMachineUpdate();
        return toDto(saved);
    }

    private void validateCreateRequest(TicketCreateRequest request) {
        if (request == null || isBlank(request.machineId()) || isBlank(request.technicianName())
                || isBlank(request.technicianId()) || isBlank(request.technicianMobile())) {
            throw new BadRequestException("machineId, technicianName, technicianId, and technicianMobile are required.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private MaintenanceTicketDTO toDto(MaintenanceTicket ticket) {
        return new MaintenanceTicketDTO(
                ticket.getId(),
                ticket.getMachine().getId(),
                ticket.getMachine().getName(),
                ticket.getTechnicianName(),
                ticket.getTechnicianId(),
                ticket.getTechnicianMobile(),
                ticket.getStatus(),
                ticket.getOpenedAt(),
                ticket.getClosedAt(),
                ticket.getNotes()
        );
    }
}
