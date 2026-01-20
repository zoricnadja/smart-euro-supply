package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.Warehouse;
import com.example.smarteurosupply.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final SectorRepository sectorRepository;
    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;
    private final LocationRepository locationRepository;

    public Warehouse createWarehouse(Warehouse warehouse, List<MultipartFile> images) {
        log.error("createWarehouse called, images={}", images.size());
        validateNameAvailable(warehouse.getName());
        log.error("name={}", warehouse.getName());
        validateCity(warehouse.getCity().getId());
        log.error("city={}", warehouse.getCity().getId());
        validateCountry(warehouse.getCountry().getId());
        log.error("country={}", warehouse.getCountry().getId());
        warehouse = warehouseRepository.save(warehouse);
        log.error("warehouse={}", warehouse);
        return warehouse;
    }

    //todo - maybe save the last sent ones and then compare with them
    private void validateCity(int cityId) {
        cityRepository.findById(cityId).orElseThrow(() -> new IllegalArgumentException("City not found"));
    }

    private void validateCountry(int countryId) {
        countryRepository.findById(countryId).orElseThrow(() -> new IllegalArgumentException("Country not found"));
    }

    private void validateNameAvailable(String name) {
        Optional<Warehouse> existingWarehouse = warehouseRepository.findByName(name);
        if (existingWarehouse.isPresent()) {
            throw new IllegalArgumentException("Name already exists");
        }
    }

    public Warehouse updateWarehouse(Warehouse warehouse) {
        warehouseRepository.findById(warehouse.getId()).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        log.error("updateWarehouse called, warehouse={}", warehouse);
        warehouse = warehouseRepository.save(warehouse);
        log.error("warehouse={}", warehouse);
        return warehouse;
    }

    public void deleteWarehouse(int warehouseId) {
        warehouseRepository.deleteById(warehouseId);
    }
}
