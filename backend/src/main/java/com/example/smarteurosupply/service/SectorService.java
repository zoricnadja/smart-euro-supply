package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.warehouse.TemperaturePointDTO;
import com.example.smarteurosupply.model.warehouse.Sector;
import com.example.smarteurosupply.model.warehouse.SectorStatus;
import com.example.smarteurosupply.model.warehouse.Temperature;
import com.example.smarteurosupply.model.warehouse.Warehouse;
import com.example.smarteurosupply.repository.warehouse.SectorRepository;
import com.example.smarteurosupply.repository.warehouse.SectorStatusRepository;
import com.example.smarteurosupply.repository.warehouse.TemperatureRepository;
import com.example.smarteurosupply.repository.warehouse.WarehouseRepository;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SectorService {

    private final SectorStatusRepository sectorStatusRepository;
    @Value("${spring.influx.warehouses-bucket}")
    private String bucket;

    private final InfluxDBClient influxDBClient;
    private final SectorRepository sectorRepository;
    private final WarehouseRepository warehouseRepository;
    private final TemperatureRepository temperatureRepository;


    @CacheEvict(value = "warehouse", key = "#warehouseId")
    @Transactional
    public Warehouse add(Sector sector, int warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new IllegalArgumentException("Warehouse with id: " + warehouseId + " does not exist"));
        Temperature temperature = new Temperature();
        temperature =  temperatureRepository.save(temperature);
        sector.setLastMeasuredTemperature(temperature);
        SectorStatus status = new SectorStatus();
        sectorStatusRepository.save(status);
        sector.setStatus(status);
        sector = sectorRepository.save(sector);
        warehouse.getSectors().add(sector);
        return warehouseRepository.save(warehouse);
    }

    @CacheEvict(value = "warehouse", key = "#warehouseId")
    @Transactional
    public Warehouse update(Sector sector, int warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        Sector oldSector = sectorRepository.findById(sector.getId()).orElseThrow(() -> new IllegalArgumentException("Sector not found"));
        if(!warehouse.getSectors().contains(oldSector)) {
            throw new IllegalArgumentException(String.format("Sector %s not in Warehouse %s", oldSector.getId(), warehouseId));
        }
        sector.setVersion(oldSector.getVersion());
        sectorRepository.save(sector);
        warehouse.getSectors().remove(oldSector);
        warehouse.getSectors().add(sector);
        return warehouseRepository.save(warehouse);
    }

    @CacheEvict(value = "warehouse", key = "#warehouseId")
    @Transactional
    public Warehouse delete(int sectorId, int warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        Sector sector = sectorRepository.findById(sectorId).orElseThrow(() -> new IllegalArgumentException("Sector not found"));
        warehouse.getSectors().remove(sector);
        sectorRepository.deleteById(sectorId);
        return warehouseRepository.save(warehouse);
    }

    @Cacheable(
            value = "sector-temperature",
            key = "#sector_id + ':' + #from.toLocalDate() + ':' + #to.toLocalDate()"
    )
    public List<TemperaturePointDTO> getSectorTemperature(String sector_id, LocalDateTime from, LocalDateTime to) {
        if (sector_id == null || !sector_id.matches("^[a-zA-Z0-9_-]+$")) {
            throw new IllegalArgumentException("Invalid sector_id format");
        }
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
                        "|> filter(fn: (r) => r[\"_measurement\"] == \"temperature_stats\") " +
                        "|> filter(fn: (r) => r[\"sector_id\"] == \"%s\") " +
                        "|> filter(fn: (r) => r[\"_field\"] == \"temperature\") " +
                        "|> aggregateWindow(every: %s, fn: mean, createEmpty: true, timeSrc:\"_start\") " +
                        "|> yield(name: \"mean\")",
                bucket, startStr, stopStr, sector_id, windowPeriod
        );

        List<FluxTable> tables = influxDBClient.getQueryApi().query(query);

        List<TemperaturePointDTO> results = new ArrayList<>();

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                Instant recordTime = record.getTime();
                if (recordTime == null) {
                    log.warn("Skipping record with null timestamp for sector {}", sector_id);
                    continue;
                }

                double value = record.getValue() != null
                        ? ((Number) record.getValue()).doubleValue()
                        : 0.0;

                results.add(new TemperaturePointDTO(
                        recordTime.atOffset(ZoneOffset.UTC),
                        value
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
