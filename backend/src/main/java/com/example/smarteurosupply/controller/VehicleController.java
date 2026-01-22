package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.vehicle.*;
import com.example.smarteurosupply.dto.warehouse.CreateWarehouseRequest;
import com.example.smarteurosupply.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {
    private final VehicleService vehicleService;

    @Autowired
    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping
    public ResponseEntity<CreatedVehicleDTO> createVehicle(@Valid @RequestPart("data") CreateVehicleDTO createVehicleDTO,
                                                           @RequestPart(value = "images", required = false) List<MultipartFile> images) throws IOException {
        CreatedVehicleDTO createdVehicle = vehicleService.createVehicle(createVehicleDTO, images);
        return new ResponseEntity<>(createdVehicle, HttpStatus.CREATED);
    }

    @PutMapping("/{vehicleId}")
    public ResponseEntity<UpdatedVehicleDTO> updateVehicle(
            @PathVariable int vehicleId,
            @Valid @RequestBody UpdateVehicleDTO updateVehicleDTO) {
        UpdatedVehicleDTO updatedVehicle = vehicleService.updateVehicle(vehicleId, updateVehicleDTO);
        return new ResponseEntity<>(updatedVehicle, HttpStatus.OK);
    }

    @GetMapping("/models/{brandId}")
    public ResponseEntity<List<GetVehicleModelDTO>> getVehicleModelsByBrandId(@PathVariable int brandId) {
        List<GetVehicleModelDTO> vehicleModels = vehicleService.getVehicleModelsByBrandId(brandId);
        return new ResponseEntity<>(vehicleModels, HttpStatus.OK);
    }

    @GetMapping("/brands")
    public ResponseEntity<List<GetVehicleBrandDTO>> getAllVehicleBrands() {
        List<GetVehicleBrandDTO> vehicleBrands = vehicleService.getAllVehicleBrands();
        return new ResponseEntity<>(vehicleBrands, HttpStatus.OK);
    }

}
