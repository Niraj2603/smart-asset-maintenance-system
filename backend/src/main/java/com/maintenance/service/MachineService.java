package com.maintenance.service;

import com.maintenance.dto.MachineDTO;
import com.maintenance.exception.ResourceNotFoundException;
import com.maintenance.model.Machine;
import com.maintenance.repository.MachineRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MachineService {

    private final MachineRepository machineRepository;

    @Transactional(readOnly = true)
    public List<MachineDTO> getAllMachines() {
        return machineRepository.findAll(Sort.by("id"))
                .stream()
                .map(MachineMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public MachineDTO getMachine(String id) {
        return MachineMapper.toDto(findMachine(id));
    }

    Machine findMachine(String id) {
        return machineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found: " + id));
    }
}
