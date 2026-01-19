package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.vehicle.CreateVehicleDTO;
import com.example.smarteurosupply.dto.vehicle.CreatedVehicleDTO;
import com.example.smarteurosupply.dto.vehicle.UpdateVehicleDTO;
import com.example.smarteurosupply.dto.vehicle.UpdatedVehicleDTO;
import com.example.smarteurosupply.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {
    private final VehicleService vehicleService;

    @Autowired
    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<CreatedVehicleDTO> createVehicle(@Valid @RequestBody CreateVehicleDTO createVehicleDTO) {
        CreatedVehicleDTO createdVehicle = vehicleService.createVehicle(createVehicleDTO);
        return new ResponseEntity<>(createdVehicle, HttpStatus.CREATED);
    }

    @PutMapping("/{vehicleId}")
    public ResponseEntity<UpdatedVehicleDTO> updateVehicle(
            @PathVariable int vehicleId,
            @Valid @RequestBody UpdateVehicleDTO updateVehicleDTO) {
        UpdatedVehicleDTO updatedVehicle = vehicleService.updateVehicle(vehicleId, updateVehicleDTO);
        return new ResponseEntity<>(updatedVehicle, HttpStatus.OK);
    }
}
