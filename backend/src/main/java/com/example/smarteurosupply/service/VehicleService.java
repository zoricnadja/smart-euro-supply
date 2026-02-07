package com.example.smarteurosupply.service;
import com.example.smarteurosupply.dto.vehicle.*;
import com.example.smarteurosupply.model.*;
import com.example.smarteurosupply.repository.*;
import com.example.smarteurosupply.util.ImageUtils;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleService {

    @Value("${spring.app.vehicle-dir}")
    private String vehicleImagesDir;
    @Value("${spring.influx.vehicles-bucket}")
    private String bucket;

    private final VehicleRepository vehicleRepository;
    private final VehicleBrandRepository vehicleBrandRepository;
    private final VehicleModelRepository vehicleModelRepository;
    private final VehicleLocationRepository vehicleLocationRepository;
    private final ModelMapper modelMapper;
    private final InfluxDBClient influxDBClient;
    private final VehicleStatusRepository vehicleStatusRepository;

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(vehicleImagesDir));
    }

    @Transactional
    public CreatedVehicleDTO createVehicle(CreateVehicleDTO createVehicleDTO, List<MultipartFile> images, String url) throws IOException {

        if(images == null || images.isEmpty()) {
            throw new IllegalArgumentException("At least one image is required");
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(createVehicleDTO.getLicensePlate());
        vehicle.setWeightLimit(createVehicleDTO.getWeightLimit());

        VehicleModel vehicleModel = vehicleModelRepository.findById(createVehicleDTO.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid model ID"));
        vehicle.setModel(vehicleModel);

        VehicleLocation location = new VehicleLocation();
        location = vehicleLocationRepository.save(location);
        vehicle.setLocation(location);

        VehicleStatus status = new VehicleStatus();
        status = vehicleStatusRepository.save(status);
        vehicle.setStatus(status);

        vehicle = vehicleRepository.save(vehicle);


        Path dir = Paths.get(vehicleImagesDir, String.valueOf(vehicle.getId()));
        url = url + vehicle.getId() + "/";
        List<String> imageUrls = ImageUtils.saveImages(images, dir, url);

        CreatedVehicleDTO createdVehicleDTO = modelMapper.map(vehicle, CreatedVehicleDTO.class);
        createdVehicleDTO.setModelId(vehicleModel.getId());
        createdVehicleDTO.setLocationId(location.getId());
        createdVehicleDTO.setImages(imageUrls);

        return createdVehicleDTO;
    }

    private List<String> getImages(int vehicleId, String url) throws IOException {
        Path dir = Paths.get(vehicleImagesDir, String.valueOf(vehicleId));
        return ImageUtils.getImages(dir, url);
    }

    @Transactional
    @CacheEvict(value = "vehicles", key = "#vehicleId")
    public GetVehicleDTO updateImages(int vehicleId, List<MultipartFile> newImages, List<String> imagesToDelete, String baseUrl) throws IOException {
        Vehicle vehicle = vehicleRepository.findByIdWithLock(vehicleId)
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found"));

        GetVehicleDTO vehicleDTO = mapToGetVehicleDTO(vehicle);

        Path directory = Paths.get(vehicleImagesDir, String.valueOf(vehicleId));
        vehicleDTO.setImageUrls(ImageUtils.updateImages(directory, newImages, imagesToDelete, baseUrl));
        return vehicleDTO;
    }

    @Transactional
    @CacheEvict(value = "vehicles", key = "#vehicleId")
    public UpdatedVehicleDTO updateVehicle(int vehicleId, UpdateVehicleDTO updateVehicleDTO) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));

        VehicleModel vehicleModel = vehicleModelRepository.findById(updateVehicleDTO.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid model ID"));
        vehicle.setModel(vehicleModel);

        vehicle.setLicensePlate(updateVehicleDTO.getLicensePlate());
        vehicle.setWeightLimit(updateVehicleDTO.getWeightLimit());

        vehicle = vehicleRepository.save(vehicle);

        UpdatedVehicleDTO updatedVehicleDTO = modelMapper.map(vehicle, UpdatedVehicleDTO.class);
        updatedVehicleDTO.setModelId(vehicleModel.getId());
        updatedVehicleDTO.setModelName(vehicleModel.getName());
        updatedVehicleDTO.setBrandId(vehicleModel.getBrand().getId());
        updatedVehicleDTO.setBrandName(vehicleModel.getBrand().getName());

        return updatedVehicleDTO;
    }

    @Cacheable(value = "vehicle-models", key = "#brandId")
    public List<GetVehicleModelDTO> getVehicleModelsByBrandId(int brandId) {
        List<VehicleModel> vehicleModels = vehicleModelRepository.findByBrandId(brandId);
        return vehicleModels.stream()
                .map(vehicleModel -> modelMapper.map(vehicleModel, GetVehicleModelDTO.class))
                .collect(Collectors.toList());
    }

    @Cacheable(value = "vehicle-brands", key = "'all'")
    public List<GetVehicleBrandDTO> getAllVehicleBrands() {
         List<VehicleBrand> vehicleBrands = vehicleBrandRepository.findAll();
         return vehicleBrands.stream()
                 .map(brand -> modelMapper.map(brand, GetVehicleBrandDTO.class))
                 .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<GetVehicleDTO> getAllDtos(VehicleFilter filter, Pageable pageable) {
        var spec = VehicleSpecification.filterBy(filter);

        Sort sort = createSort(filter.getSortBy(), filter.getSortDirection());
        PageRequest pageRequest = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort
        );

        return vehicleRepository.findAll(spec, pageRequest).map(this::mapToGetVehicleDTO);
    }

    private Sort createSort(String sortBy, String sortDirection) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        String sortField = switch (sortBy != null ? sortBy : "licensePlate") {
            case "model.name" -> "model.name";
            case "model.brand.name" -> "model.brand.name";
            default -> "licensePlate";
        };

        return Sort.by(direction, sortField);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "vehicles", key = "#id")
    public GetVehicleDTO getByIdDto(Integer id, String url) throws IOException {
        Vehicle vehicle = vehicleRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        GetVehicleDTO dto = mapToGetVehicleDTO(vehicle);
        dto.setImageUrls(getImages(id, url));
        return dto;
    }

    @Transactional
    @CacheEvict(value = "vehicles", key = "#vehicleId")
    public void deleteVehicle(int vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId).orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));

        if (vehicle.getLocation() != null) {
            int locationId = vehicle.getLocation().getId();
            vehicle.setLocation(null);
            vehicleRepository.save(vehicle);
            vehicleLocationRepository.deleteById(locationId);
        }

        Path dir = Paths.get(vehicleImagesDir, String.valueOf(vehicleId));
        try {
            ImageUtils.clearDirectory(dir);
            Files.deleteIfExists(dir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete vehicle images", e);
        }

        vehicleRepository.deleteById(vehicleId);
    }

    @Transactional(readOnly = true)
    public GetVehicleLocationDTO getVehicleLocation(Integer locationId) {
        VehicleLocation location = vehicleLocationRepository.findById(locationId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle location not found"));
        return modelMapper.map(location, GetVehicleLocationDTO.class);
    }


    public List<DistancePointDTO> getVehicleDistance(String vehicleId, LocalDateTime from, LocalDateTime to) {
        long daysBetween = ChronoUnit.DAYS.between(from, to);
        if (daysBetween > 365) {
            throw new IllegalArgumentException("Period cannot exceed one year.");
        }

        String windowPeriod = determineWindowPeriod(daysBetween);

        DateTimeFormatter fluxFormatter = DateTimeFormatter.ISO_INSTANT;

        String startStr = from.atOffset(ZoneOffset.UTC).format(fluxFormatter);
        String stopStr = to.atOffset(ZoneOffset.UTC).format(fluxFormatter);

        String query = String.format(
                "from(bucket: \"%s\") " +
                        "|> range(start: %s, stop: %s) " +
                        "|> filter(fn: (r) => r[\"_measurement\"] == \"location_stats\") " +
                        "|> filter(fn: (r) => r[\"vehicle_id\"] == \"%s\") " +
                        "|> filter(fn: (r) => r[\"_field\"] == \"distance\") " +
                        "|> aggregateWindow(every: %s, fn: sum, createEmpty: true,  timeSrc:\"_start\") " +
                        "|> yield(name: \"sum\")",
                bucket, startStr, stopStr, vehicleId, windowPeriod
        );

        List<FluxTable> tables = influxDBClient.getQueryApi().query(query);

        List<DistancePointDTO> results = new ArrayList<>();

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                results.add(new DistancePointDTO(
                        Objects.requireNonNull(record.getTime()).atOffset(ZoneOffset.UTC),
                        record.getValue() != null ? ((Number) record.getValue()).doubleValue() : 0.0
                ));
            }
        }

        return results;
    }

    private String determineWindowPeriod(long days) {
        if (days <= 7) return "1d";
        if (days <= 31) return "1d";
        if (days <= 180) return "1w";
        return "1mo";
    }

    private GetVehicleDTO mapToGetVehicleDTO(Vehicle vehicle) {
        GetVehicleDTO dto = new GetVehicleDTO();
        dto.setId(vehicle.getId());
        dto.setLicensePlate(vehicle.getLicensePlate());
        dto.setWeightLimit(vehicle.getWeightLimit());
        dto.setImageUrls(List.of());

        if (vehicle.getModel() != null) {
            dto.setModelId(vehicle.getModel().getId());
            dto.setModelName(vehicle.getModel().getName());
            if (vehicle.getModel().getBrand() != null) {
                dto.setBrandId(vehicle.getModel().getBrand().getId());
                dto.setBrandName(vehicle.getModel().getBrand().getName());
            }
        }

        if (vehicle.getStatus() != null) {
            dto.setStatusId(vehicle.getStatus().getId());
        }
        if (vehicle.getLocation() != null) {
            dto.setLocationId(vehicle.getLocation().getId());
        }

        return dto;
    }

}
