package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.warehouse.CreateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.WarehouseFilter;
import com.example.smarteurosupply.dto.warehouse.WarehouseResponse;
import com.example.smarteurosupply.mapper.WarehouseMapper;
import com.example.smarteurosupply.model.warehouse.Warehouse;
import com.example.smarteurosupply.repository.*;
import com.example.smarteurosupply.util.ImageUtils;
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
import org.springframework.transaction.annotation.Transactional;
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

    @Value("${spring.app.warehouse-dir}")
    private String warehouseDir;

    private final WarehouseRepository warehouseRepository;
    private final WarehouseMapper warehouseMapper;

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(warehouseDir));
    }

    @Transactional
    public WarehouseResponse createWarehouse(CreateWarehouseRequest request, List<MultipartFile> images, String url) throws IOException {
        Warehouse warehouse = warehouseMapper.toWarehouse(request);
        validateNameAvailable(warehouse.getName());
        warehouse = warehouseRepository.save(warehouse);
        WarehouseResponse warehouseResponse = warehouseMapper.toDto(warehouse);
        url = url + warehouse.getId() + "/";
        warehouseResponse.setImageUrls(this.saveImages(images, warehouseResponse.getId(), url));

        return warehouseResponse;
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

    @Transactional
    public Warehouse updateWarehouse(Warehouse warehouse) {
        Warehouse oldWarehouse = warehouseRepository.findById(warehouse.getId()).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        warehouse.setSectors(oldWarehouse.getSectors());
        warehouse = warehouseRepository.save(warehouse);
        return warehouse;
    }

    @Transactional
    public void deleteWarehouse(int warehouseId) {
        warehouseRepository.deleteById(warehouseId);
    }

    @Transactional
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
}
