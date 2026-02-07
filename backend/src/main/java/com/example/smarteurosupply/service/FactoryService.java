package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.factory.FactoryFilter;
import com.example.smarteurosupply.dto.factory.FactoryResponse;
import com.example.smarteurosupply.mapper.FactoryMapper;
import com.example.smarteurosupply.model.Factory;
import com.example.smarteurosupply.model.FactoryStatus;
import com.example.smarteurosupply.model.product.Product;
import com.example.smarteurosupply.repository.FactoryRepository;
import com.example.smarteurosupply.repository.FactorySpecification;
import com.example.smarteurosupply.repository.FactoryStatusRepository;
import com.example.smarteurosupply.repository.product.ProductRepository;
import com.example.smarteurosupply.util.ImageUtils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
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
public class FactoryService {
    private final FactoryRepository factoryRepository;
    private final FactoryStatusRepository factoryStatusRepository;
    private final ProductRepository productRepository;

    private final FactoryMapper factoryMapper;

    @Value("${spring.app.factory-dir}")
    private String factoryDir;

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(factoryDir));
    }

    @Transactional
    public Factory createFactory(Factory factory) {
        validateNameAvailable(factory.getName());

        FactoryStatus factoryStatus = new FactoryStatus();

        factory.setStatus(factoryStatus);
        factoryStatus.setFactory(factory);

        Factory createdFactory =  factoryRepository.save(factory);

        return createdFactory;
    }

    @CacheEvict(value = "factories", key = "#factory.id")
    @Transactional
    public Factory updateFactory(Factory factory) {
        Factory existingFactory = factoryRepository.findById(factory.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Factory not found"));

        existingFactory.setCountry(factory.getCountry());
        existingFactory.setCity(factory.getCity());
        existingFactory.setName(factory.getName());
        existingFactory.setAddress(factory.getAddress());
        existingFactory.setLatitude(factory.getLatitude());
        existingFactory.setLongitude(factory.getLongitude());

        return factoryRepository.save(existingFactory);
    }

    @CacheEvict(value = "factories", key = "#factoryId")
    @Transactional
    public void deleteFactory(int factoryId) throws IOException {
        Factory factory = factoryRepository.findById(factoryId).orElse(null);
        if (factory == null) {
            return;
        }

        List<Product> products = productRepository.findAllByFactories_Id(factoryId, Pageable.unpaged()).getContent();
        for (Product product : products) {
            product.getFactories().remove(factory);
        }
        productRepository.saveAll(products);

        factoryRepository.deleteById(factoryId);
        Path dir = Paths.get(factoryDir, String.valueOf(factoryId));
        ImageUtils.deleteDirectory(dir);
    }

    @Cacheable(value = "factories", key = "#id")
    @Transactional(readOnly = true)
    public FactoryResponse findById(Integer id) {
        Factory factory = factoryRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Factory not found"));
        return factoryMapper.toDto(factory);
    }

    @Transactional(readOnly = true)
    public Page<Factory> getAll(FactoryFilter filter, Pageable pageable) {
        Specification<Factory> spec = FactorySpecification.filterBy(filter);

        Sort sort = createSort(filter.getSortBy(), filter.getSortDirection());
        PageRequest pageRequest = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort
        );

        return factoryRepository.findAll(spec, pageRequest);
    }

    @Transactional(readOnly = true)
    public Page<Product> getFactoryProducts(int factoryId, Pageable pageable) {
        return productRepository.findAllByFactories_Id(factoryId, pageable);
    }

    @Transactional(readOnly = true)
    public FactoryStatus getFactoryStatus(int factoryId) {
        return factoryStatusRepository.findById(factoryId)
                .orElseThrow(() -> new IllegalArgumentException("Factory status not found"));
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

    private void validateNameAvailable(String name) {
        Optional<Factory> existing = factoryRepository.findByName(name);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Name already exists");
        }
    }

    public List<String> saveImages(List<MultipartFile> images, int factoryId, String url) throws IOException {
        Path dir = Paths.get(factoryDir, String.valueOf(factoryId));
        return ImageUtils.saveImages(images, dir, url);
    }

    @Cacheable(value = "factory-images", key = "#factoryId", unless = "#result == null || #result.isEmpty()")
    public List<String> getImages(int factoryId, String url) throws IOException {
        Path dir = Paths.get(factoryDir, String.valueOf(factoryId));
        return ImageUtils.getImages(dir, url);
    }

    @CacheEvict(value = "factory-images", key = "#factoryId")
    public List<String> updateImages(
            int factoryId,
            List<MultipartFile> newImages,
            List<String> imagesToDelete,
            String baseUrl
    ) throws IOException {
        Path directory = Paths.get(factoryDir, String.valueOf(factoryId));

        return ImageUtils.updateImages(
                directory,
                newImages,
                imagesToDelete,
                baseUrl
        );
    }
}
