package com.maintenance.controller;

import com.maintenance.dto.MaintenanceTicketDTO;
import com.maintenance.dto.TicketCreateRequest;
import com.maintenance.dto.TicketStatusUpdateRequest;
import com.maintenance.service.TicketService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    public ResponseEntity<MaintenanceTicketDTO> createTicket(@RequestBody TicketCreateRequest request) {
        return ResponseEntity.ok(ticketService.createTicket(request));
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceTicketDTO>> getTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/history")
    public ResponseEntity<List<MaintenanceTicketDTO>> getHistory() {
        return ResponseEntity.ok(ticketService.getHistory());
    }

    @GetMapping("/active")
    public ResponseEntity<List<MaintenanceTicketDTO>> getActiveTickets() {
        return ResponseEntity.ok(ticketService.getActiveTickets());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<MaintenanceTicketDTO> updateStatus(
            @PathVariable Long id,
            @RequestBody TicketStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(ticketService.updateStatus(id, request));
    }
}
