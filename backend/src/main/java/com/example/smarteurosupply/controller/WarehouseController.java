package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.warehouse.CreateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.UpdateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.WarehouseResponse;
import com.example.smarteurosupply.mapper.WarehouseMapper;
import com.example.smarteurosupply.model.Warehouse;
import com.example.smarteurosupply.service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
public class WarehouseController {
    private final WarehouseService warehouseService;
    private final WarehouseMapper warehouseMapper;

    //todo images
    @PostMapping
    public ResponseEntity<WarehouseResponse> createWarehouse(@Valid @RequestBody CreateWarehouseRequest createWarehouseDTO,
                                                             @RequestPart("images") List<MultipartFile> images) {
        Warehouse warehouse = warehouseMapper.toWarehouse(createWarehouseDTO);
        warehouse = warehouseService.createWarehouse(warehouse, images);
        return new ResponseEntity<>(warehouseMapper.toDto(warehouse), HttpStatus.CREATED);
    }

    @PutMapping("/{warehouseId}")
    public ResponseEntity<WarehouseResponse> updateWarehouse(
            @PathVariable int warehouseId,
            @Valid @RequestBody UpdateWarehouseRequest updateWarehouseDTO) {
        WarehouseResponse updatedWarehouse = warehouseService.updateWarehouse(warehouseId, updateWarehouseDTO);
        return new ResponseEntity<>(updatedWarehouse, HttpStatus.OK);
    }
}
