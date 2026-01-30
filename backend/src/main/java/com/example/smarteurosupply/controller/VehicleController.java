package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.vehicle.*;
import com.example.smarteurosupply.service.VehicleService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {
    private final VehicleService vehicleService;

    @Autowired
    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping(consumes = {"multipart/form-data"})
    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    public ResponseEntity<CreatedVehicleDTO> createVehicle(HttpServletRequest request, @Valid @RequestPart("data") CreateVehicleDTO createVehicleDTO,
                                                           @RequestPart(value = "images", required = false) List<MultipartFile> images) throws IOException {
        String url = request.getScheme() + "://" +
                request.getServerName() + "/api/v1/files/vehicles/";

        CreatedVehicleDTO createdVehicle = vehicleService.createVehicle(createVehicleDTO, images, url);

        return new ResponseEntity<>(createdVehicle, HttpStatus.CREATED);
    }

    @PutMapping("/{vehicleId}")
    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    public ResponseEntity<UpdatedVehicleDTO> updateVehicle(
            @PathVariable int vehicleId,
            @Valid @RequestBody UpdateVehicleDTO updateVehicleDTO) {
        UpdatedVehicleDTO updatedVehicle = vehicleService.updateVehicle(vehicleId, updateVehicleDTO);
        return new ResponseEntity<>(updatedVehicle, HttpStatus.OK);
    }

    @PutMapping(value = "/{vehicleId}/images", consumes = {"multipart/form-data"})
    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    public ResponseEntity<GetVehicleDTO> updateVehicleImages(
            @PathVariable Integer vehicleId,
            @RequestPart(value = "newImages", required = false) List<MultipartFile> newImages,
            @RequestPart(value = "imagesToDelete", required = false) List<String> imagesToDelete,
            HttpServletRequest request
    ) throws IOException {
        GetVehicleDTO vehicleDto = vehicleService.getByIdDto(vehicleId);
        String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/vehicles/" + vehicleId + "/";

        vehicleDto.setImageUrls(vehicleService.updateImages(vehicleId, newImages, imagesToDelete, url));
        return ResponseEntity.ok(vehicleDto);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    public Page<GetVehicleDTO> getVehicles(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<Integer> brandIds,
            @RequestParam(required = false) List<Integer> modelIds,
            @RequestParam(required = false) Float minWeightLimit,
            @RequestParam(required = false) Float maxWeightLimit,
            @RequestParam(defaultValue = "licensePlate") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            Pageable pageable
    ) {
        VehicleFilter filter = VehicleFilter.builder()
                .search(search)
                .brandIds(brandIds)
                .modelIds(modelIds)
                .minWeightLimit(minWeightLimit)
                .maxWeightLimit(maxWeightLimit)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        return vehicleService.getAllDtos(filter, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    public ResponseEntity<GetVehicleDTO> getVehicleById(@PathVariable Integer id, HttpServletRequest request) throws IOException {
        GetVehicleDTO response = vehicleService.getByIdDto(id);
        String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/vehicles/" + id + "/";
        response.setImageUrls(vehicleService.getImages(id, url));
        return ResponseEntity.ok(response);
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

    @DeleteMapping("/{vehicleId}")
    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    public ResponseEntity<Void> deleteVehicle(@PathVariable int vehicleId) {
        vehicleService.deleteVehicle(vehicleId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    @GetMapping("/{id}/distance-stats")
    public ResponseEntity<List<DistancePointDTO>> getDistanceStats(
            @PathVariable String id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        return ResponseEntity.ok(vehicleService.getVehicleDistance(id, from, to));
    }

}
