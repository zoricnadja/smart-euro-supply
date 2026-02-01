package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.vehicle.GetVehicleStatusDTO;
import com.example.smarteurosupply.model.Vehicle;
import com.example.smarteurosupply.model.VehicleStatus;
import com.example.smarteurosupply.repository.VehicleRepository;
import com.example.smarteurosupply.repository.VehicleStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleStatusService {
    private final VehicleStatusRepository vehicleStatusRepository;
    private final VehicleRepository vehicleRepository;

    @Transactional
    public List<Integer> markInactiveVehicles(LocalDateTime thresholdTime) {
        List<VehicleStatus> vehicleStatuses = vehicleStatusRepository.findByIsUpTrueAndLastHealthcheckBeforeOrIsUpTrueAndLastHealthcheckIsNull(thresholdTime);

        for (VehicleStatus status : vehicleStatuses) {
            status.setIsUp(false);
        }

        vehicleStatusRepository.saveAll(vehicleStatuses);

        return vehicleStatuses.stream().map(VehicleStatus::getId).toList();
    }

    @Transactional(readOnly = true)
    public GetVehicleStatusDTO getVehicleStatus(Integer vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found for id: " + vehicleId));

        VehicleStatus status = vehicleStatusRepository.findById(vehicle.getStatus().getId())
                .orElseThrow(() -> new RuntimeException("VehicleStatus not found for id: " + vehicle.getStatus().getId()));

        GetVehicleStatusDTO dto = new GetVehicleStatusDTO();
        dto.setVehicleId(vehicleId);
        dto.setVehicleStatusId(status.getId());
        dto.setIsUp(status.getIsUp());

        return dto;
    }
}
