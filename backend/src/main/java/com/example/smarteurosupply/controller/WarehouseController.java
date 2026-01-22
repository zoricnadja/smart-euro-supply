package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.warehouse.CreateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.UpdateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.WarehouseResponse;
import com.example.smarteurosupply.mapper.WarehouseMapper;
import com.example.smarteurosupply.model.Warehouse;
import com.example.smarteurosupply.service.WarehouseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
@Slf4j
public class WarehouseController {
    private final WarehouseService warehouseService;
    private final WarehouseMapper warehouseMapper;

    @GetMapping
    @PreAuthorize("hasAuthority('MANAGER')")
    public Page<WarehouseResponse> getWarehouses(Pageable pageable) {
        return warehouseService.getAll(pageable).map(warehouseMapper::toDto);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<WarehouseResponse> getWarehouseById(@PathVariable Integer id, HttpServletRequest request) throws IOException {
        WarehouseResponse response = warehouseMapper.toDto(warehouseService.findById(id));
        String url = request.getScheme() + "://" +
                request.getServerName() + "/api/v1/files/warehouses/" + id + "/";
        response.setImageUrls(warehouseService.getImages(id, url));
        return ResponseEntity.ok(response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('MANAGER')")
    public ResponseEntity<WarehouseResponse> createWarehouse(
            HttpServletRequest request,
            @Valid @RequestPart("data") CreateWarehouseRequest createWarehouseDTO,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) throws IOException {

        Warehouse warehouse = warehouseMapper.toWarehouse(createWarehouseDTO);

        warehouse = warehouseService.createWarehouse(warehouse);
        WarehouseResponse warehouseResponse = warehouseMapper.toDto(warehouse);
        String url = request.getScheme() + "://" +
                request.getServerName() + "/api/v1/files/warehouses/" + warehouse.getId() + "/";

        warehouseResponse.setImageUrls(warehouseService.saveImages(images, warehouseResponse.getId(), url));
        return new ResponseEntity<>(warehouseResponse, HttpStatus.CREATED);
    }

    @PutMapping
    @PreAuthorize("hasAuthority('MANAGER')")
    public ResponseEntity<WarehouseResponse> updateWarehouse(
            @Valid @RequestBody UpdateWarehouseRequest updateWarehouseDTO) {
        Warehouse warehouse = warehouseMapper.toWarehouse(updateWarehouseDTO);
        warehouse = warehouseService.updateWarehouse(warehouse);
        return ResponseEntity.ok(warehouseMapper.toDto(warehouse));
    }

    @PutMapping(value = "/{warehouseId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> updateWarehouseImages(
            @PathVariable int warehouseId,
            @RequestParam("images") List<MultipartFile> images,
            HttpServletRequest request
            ) throws IOException {
        String url = request.getScheme() + "://" +
                request.getServerName() + "/api/v1/files/warehouses/" + warehouseId + "/";
        warehouseService.saveImages(images, warehouseId, url);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(value = "/{warehouseId}")
    @PreAuthorize("hasAuthority('MANAGER')")
    public ResponseEntity<Void> deleteWarehouse(@PathVariable int warehouseId) {
        warehouseService.deleteWarehouse(warehouseId);
        return ResponseEntity.noContent().build();
    }
}
