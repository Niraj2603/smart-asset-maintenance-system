package com.maintenance.service;

import com.maintenance.dto.MachineDTO;
import com.maintenance.model.Machine;

final class MachineMapper {

    private MachineMapper() {
    }

    static MachineDTO toDto(Machine machine) {
        return new MachineDTO(
                machine.getId(),
                machine.getName(),
                machine.getManufacturerName(),
                machine.getModelNumber(),
                machine.getPurchaseDate(),
                machine.getWarrantyExpiryDate(),
                machine.getHealthStatus(),
                machine.isUnderMaintenance()
        );
    }
}
