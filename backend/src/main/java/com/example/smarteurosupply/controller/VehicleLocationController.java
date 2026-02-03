package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.vehicle.GetVehicleLocationDTO;
import com.example.smarteurosupply.service.VehicleService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/vehicle-locations")
@RequiredArgsConstructor
public class VehicleLocationController {
    private final VehicleService vehicleService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    public ResponseEntity<GetVehicleLocationDTO> getVehicleLocationById(@PathVariable Integer id){
        return ResponseEntity.ok(vehicleService.getVehicleLocation(id));
    }
}
