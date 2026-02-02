package com.example.smarteurosupply.controller;


import com.example.smarteurosupply.dto.vehicle.GetVehicleLocationDTO;
import com.example.smarteurosupply.dto.vehicle.GetVehicleStatusDTO;
import com.example.smarteurosupply.service.VehicleService;
import com.example.smarteurosupply.service.VehicleStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/vehicle-statuses")
@RequiredArgsConstructor
public class VehicleStatusController {

    private final VehicleStatusService vehicleStatusService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    public ResponseEntity<GetVehicleStatusDTO> getVehicleStatusById(@PathVariable Integer id){
        return ResponseEntity.ok(vehicleStatusService.getVehicleStatus(id));
    }
}
