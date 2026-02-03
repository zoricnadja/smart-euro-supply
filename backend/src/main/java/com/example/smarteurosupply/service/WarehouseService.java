package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.warehouse.CreateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.WarehouseFilter;
import com.example.smarteurosupply.dto.warehouse.WarehouseResponse;
import com.example.smarteurosupply.mapper.WarehouseMapper;
import com.example.smarteurosupply.model.warehouse.Warehouse;
import com.example.smarteurosupply.repository.warehouse.SectorRepository;
import com.example.smarteurosupply.repository.warehouse.TemperatureRepository;
import com.example.smarteurosupply.repository.warehouse.WarehouseRepository;
import com.example.smarteurosupply.repository.warehouse.WarehouseSpecification;
import com.example.smarteurosupply.util.ImageUtils;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class WarehouseService {

    @Value("${spring.app.warehouse-dir}")
    private String warehouseDir;

    private final TemperatureRepository temperatureRepository;
    private final SectorRepository sectorRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseMapper warehouseMapper;

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(warehouseDir));
    }

    @Transactional
    public WarehouseResponse createWarehouse(CreateWarehouseRequest request, List<MultipartFile> images, String url) throws IOException {
        Warehouse warehouse = warehouseMapper.toWarehouse(request);
        warehouse = warehouseRepository.save(warehouse);
        WarehouseResponse warehouseResponse = warehouseMapper.toDto(warehouse);
        url = url + warehouse.getId() + "/";
        warehouseResponse.setImageUrls(this.saveImages(images, warehouseResponse.getId(), url));

        return warehouseResponse;
    }

    @CachePut(value = "warehouse-images", key = "#warehouseId")
    public List<String> saveImages(List<MultipartFile> images, int warehouseId, String url) throws IOException {
        Path dir = Paths.get(warehouseDir, String.valueOf(warehouseId));
        return ImageUtils.saveImages(images, dir, url);
    }

    @Cacheable(value = "warehouse-images", key = "#warehouseId")
    public List<String> getImages(int warehouseId, String url) throws IOException {
        Path dir = Paths.get(warehouseDir, String.valueOf(warehouseId));
        return ImageUtils.getImages(dir, url);
    }

    @Transactional
    @CacheEvict(value = "warehouse", key = "#warehouse.id")
    public Warehouse updateWarehouse(Warehouse warehouse) {
        Warehouse oldWarehouse = warehouseRepository.findById(warehouse.getId())
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        warehouse.setSectors(oldWarehouse.getSectors());
        warehouse = warehouseRepository.save(warehouse);
        return warehouse;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "warehouse", key = "#warehouseId"),
            @CacheEvict(value = "warehouse-images", key = "#warehouseId"),
            @CacheEvict(value = "sector-temperature", allEntries = true)
    })
    public void deleteWarehouse(int warehouseId) throws IOException {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        warehouse.getSectors().forEach(sector ->
                {
                    temperatureRepository.delete(sector.getLastMeasuredTemperature());
                    sectorRepository.deleteById(sector.getId());
                }
        );
        warehouseRepository.deleteById(warehouseId);
        Path dir = Paths.get(warehouseDir, String.valueOf(warehouseId));
        ImageUtils.deleteDirectory(dir);
    }

    @Transactional(readOnly = true)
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

    @Cacheable(value = "warehouse", key = "#id")
    @Transactional(readOnly = true)
    public WarehouseResponse findById(Integer id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        return warehouseMapper.toDto(warehouse);
    }

    @Caching(
            put = @CachePut(value = "warehouse-images", key = "#warehouseId"),
            evict = @CacheEvict(value = "warehouse", key = "#warehouseId")
    )
    @Transactional
    public WarehouseResponse updateImages(
            int warehouseId,
            List<MultipartFile> newImages,
            List<String> imagesToDelete,
            String baseUrl
    ) throws IOException {
        Warehouse warehouse = warehouseRepository.findByIdWithLock(warehouseId)
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found"));

        Path directory = Paths.get(warehouseDir, String.valueOf(warehouseId));

        List<String> updatedImageUrls = ImageUtils.updateImages(
                directory,
                newImages,
                imagesToDelete,
                baseUrl
        );

        WarehouseResponse response = warehouseMapper.toDto(warehouse);
        response.setImageUrls(updatedImageUrls);

        return response;
    }
}