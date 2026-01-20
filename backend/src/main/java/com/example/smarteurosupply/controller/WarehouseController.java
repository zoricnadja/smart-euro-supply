package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.warehouse.CreateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.UpdateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.WarehouseResponse;
import com.example.smarteurosupply.mapper.WarehouseMapper;
import com.example.smarteurosupply.model.Warehouse;
import com.example.smarteurosupply.service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
@Slf4j
public class WarehouseController {
    private final WarehouseService warehouseService;
    private final WarehouseMapper warehouseMapper;

    //todo images
    @PostMapping
    @PreAuthorize("hasAuthority('MANAGER')")
    public ResponseEntity<WarehouseResponse> createWarehouse(@Valid @RequestBody CreateWarehouseRequest createWarehouseDTO,
                                                             @RequestPart("images") List<MultipartFile> images) {
        Warehouse warehouse = warehouseMapper.toWarehouse(createWarehouseDTO);
        log.error("createWarehouse={}", warehouse);
        log.info("from={}", createWarehouseDTO);
        warehouse = warehouseService.createWarehouse(warehouse, images);
        return new ResponseEntity<>(warehouseMapper.toDto(warehouse), HttpStatus.CREATED);
    }

    @PutMapping
    public ResponseEntity<WarehouseResponse> updateWarehouse(
            @Valid @RequestBody UpdateWarehouseRequest updateWarehouseDTO) {
        Warehouse warehouse = warehouseMapper.toWarehouse(updateWarehouseDTO);
        warehouse = warehouseService.updateWarehouse(warehouse);
        return ResponseEntity.ok(warehouseMapper.toDto(warehouse));
    }

    @DeleteMapping(value = "/{warehouseId}")
    public ResponseEntity<Void> deleteWarehouse(@PathVariable int warehouseId) {
        warehouseService.deleteWarehouse(warehouseId);
        return ResponseEntity.noContent().build();
    }
}
