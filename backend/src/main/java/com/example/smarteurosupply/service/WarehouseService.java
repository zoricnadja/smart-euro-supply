package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.warehouse.TemperaturePointDTO;
import com.example.smarteurosupply.dto.warehouse.WarehouseFilter;
import com.example.smarteurosupply.model.warehouse.Warehouse;
import com.example.smarteurosupply.repository.*;
import com.example.smarteurosupply.util.ImageUtils;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseService {

    @Value("${spring.app.warehouse-dir}")
    private String warehouseDir;
    @Value("${spring.influx.warehouses-bucket}")
    private String bucket;

    private final InfluxDBClient influxDBClient;
    private final WarehouseRepository warehouseRepository;

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(warehouseDir));
    }
    public Warehouse createWarehouse(Warehouse warehouse) {
        validateNameAvailable(warehouse.getName());
        warehouse = warehouseRepository.save(warehouse);
        return warehouse;
    }

    public List<String> saveImages(List<MultipartFile> images, int warehouseId, String url) throws IOException {
        Path dir = Paths.get(warehouseDir, String.valueOf(warehouseId));
        return ImageUtils.saveImages(images, dir, url);
    }

    public List<String> getImages(int warehouseId, String url) throws IOException {
        Path dir = Paths.get(warehouseDir, String.valueOf(warehouseId));
        return ImageUtils.getImages(dir, url);
    }

    private void validateNameAvailable(String name) {
        Optional<Warehouse> existingWarehouse = warehouseRepository.findByName(name);
        if (existingWarehouse.isPresent()) {
            throw new IllegalArgumentException("Name already exists");
        }
    }

    public Warehouse updateWarehouse(Warehouse warehouse) {
        Warehouse oldWarehouse = warehouseRepository.findById(warehouse.getId()).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        warehouse.setSectors(oldWarehouse.getSectors());
        warehouse = warehouseRepository.save(warehouse);
        return warehouse;
    }

    public void deleteWarehouse(int warehouseId) {
        warehouseRepository.deleteById(warehouseId);
    }

    public Page<Warehouse> getAll(WarehouseFilter filter, Pageable pageable) {
        Specification<Warehouse> spec = WarehouseSpecification.filterBy(filter);

        Sort sort = createSort(filter.getSortBy(), filter.getSortDirection());
        PageRequest pageRequest = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort
        );

        return warehouseRepository.findAll(spec, pageRequest);
    }

    private Sort createSort(String sortBy, String sortDirection) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        String sortField = switch (sortBy != null ? sortBy : "name") {
            case "country.name" -> "country.name";
            case "city.name" -> "city.name";
            default -> "name";
        };

        return Sort.by(direction, sortField);
    }

    public Warehouse findById(Integer id) {
        return warehouseRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
    }

    public List<String> updateImages(
            int warehouseId,
            List<MultipartFile> newImages,
            List<String> imagesToDelete,
            String baseUrl
    ) throws IOException {
        Path directory = Paths.get(warehouseDir, String.valueOf(warehouseId));

        return ImageUtils.updateImages(
                directory,
                newImages,
                imagesToDelete,
                baseUrl
        );
    }

    public List<TemperaturePointDTO> getSectorTemperature(String sector_id, String warehouse_id, LocalDateTime from, LocalDateTime to) {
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
                        "|> filter(fn: (r) => r[\"warehouse_id\"] == \"%s\") " +
                        "|> filter(fn: (r) => r[\"sector_id\"] == \"%s\") " +
                        "|> filter(fn: (r) => r[\"_field\"] == \"temperature\") " +
                        "|> aggregateWindow(every: %s, fn: sum, createEmpty: true) " +
                        "|> yield(name: \"sum\")",
                bucket, startStr, stopStr, warehouse_id, sector_id, windowPeriod
        );

        List<FluxTable> tables = influxDBClient.getQueryApi().query(query);

        List<TemperaturePointDTO> results = new ArrayList<>();

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                results.add(new TemperaturePointDTO(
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
}
