package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.Warehouse;
import com.example.smarteurosupply.repository.*;
import com.example.smarteurosupply.util.ImageUtils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    @Value("${spring.app.warehouse-dir}")
    private String warehouseDir;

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
        warehouseRepository.findById(warehouse.getId()).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        log.error("updateWarehouse called, warehouse={}", warehouse);
        warehouse = warehouseRepository.save(warehouse);
        log.error("warehouse={}", warehouse);
        return warehouse;
    }

    public void deleteWarehouse(int warehouseId) {
        warehouseRepository.deleteById(warehouseId);
    }

    public Page<Warehouse> getAll(Pageable pageable) {
        return warehouseRepository.findAll(pageable);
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
}
