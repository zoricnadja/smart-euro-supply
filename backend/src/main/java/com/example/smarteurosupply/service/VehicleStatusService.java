package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.VehicleStatus;
import com.example.smarteurosupply.repository.VehicleStatusRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VehicleStatusService {
    private final VehicleStatusRepository vehicleStatusRepository;

    public VehicleStatusService(VehicleStatusRepository vehicleStatusRepository) {
        this.vehicleStatusRepository = vehicleStatusRepository;
    }

    @Transactional
    public List<Integer> markInactiveVehicles(LocalDateTime thresholdTime) {
        List<VehicleStatus> vehicleStatuses = vehicleStatusRepository.findByIsUpTrueAndLastHealthcheckBeforeOrIsUpTrueAndLastHealthcheckIsNull(thresholdTime);

        for (VehicleStatus status : vehicleStatuses) {
            status.setIsUp(false);
        }

        vehicleStatusRepository.saveAll(vehicleStatuses);

        return vehicleStatuses.stream().map(VehicleStatus::getId).toList();
    }
}
