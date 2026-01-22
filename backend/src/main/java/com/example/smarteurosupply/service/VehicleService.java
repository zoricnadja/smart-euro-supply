package com.example.smarteurosupply.service;
import com.example.smarteurosupply.dto.vehicle.*;
import com.example.smarteurosupply.model.Vehicle;
import com.example.smarteurosupply.model.VehicleBrand;
import com.example.smarteurosupply.model.VehicleLocation;
import com.example.smarteurosupply.model.VehicleModel;
import com.example.smarteurosupply.repository.VehicleBrandRepository;
import com.example.smarteurosupply.repository.VehicleLocationRepository;
import com.example.smarteurosupply.repository.VehicleModelRepository;
import com.example.smarteurosupply.repository.VehicleRepository;
import com.example.smarteurosupply.util.ImageUtils;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class VehicleService {

    @Value("${spring.app.vehicle-dir}")
    private String vehicleImagesDir;

    private final VehicleRepository vehicleRepository;
    private final VehicleBrandRepository vehicleBrandRepository;
    private final VehicleModelRepository vehicleModelRepository;
    private final VehicleLocationRepository vehicleLocationRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public VehicleService(VehicleRepository vehicleRepository, VehicleBrandRepository vehicleBrandRepository , VehicleModelRepository vehicleModelRepository, VehicleLocationRepository vehicleLocationRepository, ModelMapper modelMapper) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleModelRepository = vehicleModelRepository;
        this.vehicleLocationRepository = vehicleLocationRepository;
        this.modelMapper = modelMapper;
        this.vehicleBrandRepository = vehicleBrandRepository;
    }

    public CreatedVehicleDTO createVehicle(CreateVehicleDTO createVehicleDTO, List<MultipartFile> images) throws IOException {
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(createVehicleDTO.getLicensePlate());
        vehicle.setWeightLimit(createVehicleDTO.getWeightLimit());

        VehicleModel vehicleModel = vehicleModelRepository.findById(createVehicleDTO.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid model ID"));
        vehicle.setModel(vehicleModel);

        VehicleLocation location = new VehicleLocation();
        location = vehicleLocationRepository.save(location);
        vehicle.setLocation(location);

        vehicle = vehicleRepository.save(vehicle);

        ImageUtils.saveImages(images, Paths.get(vehicleImagesDir, "vehicle_" + vehicle.getId()),"");

        CreatedVehicleDTO createdVehicleDTO = modelMapper.map(vehicle, CreatedVehicleDTO.class);
        createdVehicleDTO.setModelId(vehicleModel.getId());
        createdVehicleDTO.setLocationId(location.getId());

        return createdVehicleDTO;
    }

    public UpdatedVehicleDTO updateVehicle(int vehicleId, UpdateVehicleDTO updateVehicleDTO) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));

        VehicleModel vehicleModel = vehicleModelRepository.findById(updateVehicleDTO.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid model ID"));
        vehicle.setModel(vehicleModel);

        //TODO check image upload
        vehicle.setImages(updateVehicleDTO.getImages());

        vehicle.setLicensePlate(updateVehicleDTO.getLicensePlate());
        vehicle.setWeightLimit(updateVehicleDTO.getWeightLimit());

        vehicle = vehicleRepository.save(vehicle);

        UpdatedVehicleDTO updatedVehicleDTO = modelMapper.map(vehicle, UpdatedVehicleDTO.class);
        updatedVehicleDTO.setModelId(vehicleModel.getId());

        return updatedVehicleDTO;
    }

    public List<GetVehicleModelDTO> getVehicleModelsByBrandId(int brandId) {
        List<VehicleModel> vehicleModels = vehicleModelRepository.findByBrandId(brandId);
        return vehicleModels.stream()
                .map(vehicleModel -> modelMapper.map(vehicleModel, GetVehicleModelDTO.class))
                .collect(Collectors.toList());
    }

    public List<GetVehicleBrandDTO> getAllVehicleBrands() {
         List<VehicleBrand> vehicleBrands = vehicleBrandRepository.findAll();
         return vehicleBrands.stream()
                 .map(brand -> modelMapper.map(brand, GetVehicleBrandDTO.class))
                 .collect(Collectors.toList());
    }
}