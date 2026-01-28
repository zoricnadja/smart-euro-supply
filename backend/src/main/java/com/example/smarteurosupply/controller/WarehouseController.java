package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.warehouse.*;
import com.example.smarteurosupply.mapper.SectorMapper;
import com.example.smarteurosupply.mapper.WarehouseMapper;
import com.example.smarteurosupply.model.warehouse.Sector;
import com.example.smarteurosupply.model.warehouse.Warehouse;
import com.example.smarteurosupply.service.SectorService;
import com.example.smarteurosupply.service.WarehouseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
@Slf4j
public class WarehouseController {
    private final WarehouseService warehouseService;
    private final WarehouseMapper warehouseMapper;
    private final SectorMapper sectorMapper;
    private final SectorService sectorService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public Page<WarehouseResponse> getWarehouses(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<Long> countryIds,
            @RequestParam(required = false) List<Long> cityIds,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            Pageable pageable
    ) {
        WarehouseFilter filter = WarehouseFilter.builder()
                .search(search)
                .countryIds(countryIds)
                .cityIds(cityIds)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        return warehouseService.getAll(filter, pageable)
                .map(warehouseMapper::toDto);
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
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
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
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<WarehouseResponse> updateWarehouse(
            @Valid @RequestBody UpdateWarehouseRequest updateWarehouseDTO) {
        Warehouse warehouse = warehouseMapper.toWarehouse(updateWarehouseDTO);
        warehouse = warehouseService.updateWarehouse(warehouse);
        return ResponseEntity.ok(warehouseMapper.toDto(warehouse));
    }

    @PutMapping(value = "/{warehouseId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<WarehouseResponse> updateWarehouseImages(
            @PathVariable Integer warehouseId,
            @RequestPart(value = "newImages", required = false) List<MultipartFile> newImages,
            @RequestPart(value = "imagesToDelete", required = false) List<String> imagesToDelete,
            HttpServletRequest request
            ) throws IOException {
        Warehouse warehouse = warehouseService.findById(warehouseId);
        WarehouseResponse warehouseResponse = warehouseMapper.toDto(warehouse);
        String url = request.getScheme() + "://" +
                request.getServerName() + "/api/v1/files/warehouses/" + warehouse.getId() + "/";

        warehouseResponse.setImageUrls(warehouseService.updateImages(warehouseResponse.getId(), newImages, imagesToDelete, url));
        return ResponseEntity.ok(warehouseResponse);
    }

    @DeleteMapping(value = "/{warehouseId}")
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<Void> deleteWarehouse(@PathVariable int warehouseId) {
        warehouseService.deleteWarehouse(warehouseId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{warehouseId}/sectors", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<WarehouseResponse> addSector(
            @Valid @RequestBody CreateSectorRequest dto,
            @PathVariable int warehouseId) {
        Sector sector = sectorMapper.toSector(dto);
        Warehouse warehouse = sectorService.add(sector, warehouseId);
        return new ResponseEntity<>(warehouseMapper.toDto(warehouse), HttpStatus.CREATED);
    }

    @PutMapping(value = "/{warehouseId}/sectors", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<SectorResponse> updateSector(
            @Valid @RequestBody UpdateSectorRequest updateSectorDTO,
            @PathVariable int warehouseId) {
        Sector sector = sectorMapper.toSector(updateSectorDTO);
        sector = sectorService.update(sector, warehouseId);
        return ResponseEntity.ok(sectorMapper.toDto(sector));
    }

    @DeleteMapping(value = "/{warehouseId}/sectors/{sectorId}")
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<WarehouseResponse> deleteSector(@PathVariable int sectorId, @PathVariable int warehouseId) {
        Warehouse warehouse = sectorService.delete(sectorId, warehouseId);
        return ResponseEntity.ok(warehouseMapper.toDto(warehouse));
    }

    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    @GetMapping("{warehouse_id}/sectors/{sector_id}/temperature-stats")
    public ResponseEntity<List<TemperaturePointDTO>> getTemperatureStats(
            @PathVariable String sector_id,
            @PathVariable String warehouse_id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        return ResponseEntity.ok(warehouseService.getSectorTemperature(sector_id, warehouse_id, from, to));
    }
}
