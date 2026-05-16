package com.maintenance.service;

import com.maintenance.repository.MachineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MachineUpdateService {

    private final MachineRepository machineRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public void broadcastMachineUpdate() {
        var machines = machineRepository.findAll(Sort.by("id"))
                .stream()
                .map(MachineMapper::toDto)
                .toList();

        messagingTemplate.convertAndSend("/topic/machines", machines);
    }
}
