package com.maintenance.repository;

import com.maintenance.model.MaintenanceTicket;
import com.maintenance.model.TicketStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceTicketRepository extends JpaRepository<MaintenanceTicket, Long> {
    boolean existsByMachine_IdAndStatusIn(String machineId, Collection<TicketStatus> statuses);

    List<MaintenanceTicket> findAllByOrderByOpenedAtDesc();

    List<MaintenanceTicket> findByStatusInOrderByOpenedAtDesc(Collection<TicketStatus> statuses);

    List<MaintenanceTicket> findByStatusOrderByClosedAtDesc(TicketStatus status);

    Optional<MaintenanceTicket> findFirstByMachine_IdAndStatusOrderByClosedAtDesc(
            String machineId,
            TicketStatus status
    );
}
