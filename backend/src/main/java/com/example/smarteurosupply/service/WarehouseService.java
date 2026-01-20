package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.Warehouse;
import com.example.smarteurosupply.repository.LocationRepository;
import com.example.smarteurosupply.repository.SectorRepository;
import com.example.smarteurosupply.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final SectorRepository sectorRepository;
    private final LocationRepository locationRepository;
    private final ModelMapper modelMapper;

    public CreatedWarehouseDTO createWarehouse(CreateWarehouseDTO createWarehouseDTO) {
        Warehouse warehouse = modelMapper.map(createWarehouseDTO, Warehouse.class);

        WarehouseModel warehouseModel = warehouseModelRepository.findById(createWarehouseDTO.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid model ID"));
        warehouse.setModel(warehouseModel);

        //TODO check image upload
        warehouse.setImages(createWarehouseDTO.getImages());

        WarehouseLocation location = new WarehouseLocation();
        location = warehouseLocationRepository.save(location);
        warehouse.setLocation(location);

        warehouse = warehouseRepository.save(warehouse);

        CreatedWarehouseDTO createdWarehouseDTO = modelMapper.map(warehouse, CreatedWarehouseDTO.class);
        createdWarehouseDTO.setModelId(warehouseModel.getId());
        createdWarehouseDTO.setLocationId(location.getId());

        return createdWarehouseDTO;
    }

    public UpdatedWarehouseDTO updateWarehouse(int warehouseId, UpdateWarehouseDTO updateWarehouseDTO) {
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

        UpdatedWarehouseDTO updatedWarehouseDTO = modelMapper.map(warehouse, UpdatedWarehouseDTO.class);
        updatedWarehouseDTO.setModelId(warehouseModel.getId());

        return updatedWarehouseDTO;
    }
}
