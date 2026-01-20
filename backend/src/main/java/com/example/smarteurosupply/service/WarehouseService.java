package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.warehouse.UpdateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.WarehouseResponse;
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
        validateNameAvailable(warehouse.getName());
        validateCity(warehouse.getCity().getId());
        validateCountry(warehouse.getCountry().getId());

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


    public Warehouse updateWarehouse(int warehouseId, UpdateWarehouseRequest updateWarehouseDTO) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));

        WarehouseModel warehouseModel = warehouseModelRepository.findById(updateWarehouseDTO.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid model ID"));
        warehouse.setModel(warehouseModel);

        //TODO check image upload
        warehouse.setImages(updateWarehouseDTO.getImages());

        warehouse.setLicensePlate(updateWarehouseDTO.getLicensePlate());
        warehouse.setWeightLimit(updateWarehouseDTO.getWeightLimit());

        warehouse = warehouseRepository.save(warehouse);

        WarehouseResponse updatedWarehouseDTO = modelMapper.map(warehouse, WarehouseResponse.class);
        updatedWarehouseDTO.setModelId(warehouseModel.getId());

        return updatedWarehouseDTO;
    }
}
