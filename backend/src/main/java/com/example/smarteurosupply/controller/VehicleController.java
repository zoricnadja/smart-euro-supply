package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.vehicle.CreateVehicleDTO;
import com.example.smarteurosupply.dto.vehicle.CreatedVehicleDTO;
import com.example.smarteurosupply.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
