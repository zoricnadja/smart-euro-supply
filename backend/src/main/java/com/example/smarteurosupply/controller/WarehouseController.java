package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.warehouse.CreateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.UpdateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.WarehouseResponse;
import com.example.smarteurosupply.service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
public class WarehouseController {
    private final WarehouseService warehouseService;

    //todo images
    @PostMapping
    public ResponseEntity<WarehouseResponse> createWarehouse(@Valid @RequestBody CreateWarehouseRequest createWarehouseDTO) {
        WarehouseResponse createdWarehouse = warehouseService.createWarehouse(createWarehouseDTO);
        return new ResponseEntity<>(createdWarehouse, HttpStatus.CREATED);
    }

    @PutMapping("/{warehouseId}")
    public ResponseEntity<WarehouseResponse> updateWarehouse(
            @PathVariable int warehouseId,
            @Valid @RequestBody UpdateWarehouseRequest updateWarehouseDTO) {
        WarehouseResponse updatedWarehouse = warehouseService.updateWarehouse(warehouseId, updateWarehouseDTO);
        return new ResponseEntity<>(updatedWarehouse, HttpStatus.OK);
    }
}
