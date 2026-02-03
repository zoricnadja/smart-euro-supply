package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.product.ProductFilter;
import com.example.smarteurosupply.dto.product.ProductResponse;
import com.example.smarteurosupply.mapper.ProductMapper;
import com.example.smarteurosupply.model.product.Product;
import com.example.smarteurosupply.repository.product.ProductRepository;
import com.example.smarteurosupply.repository.product.ProductSpecification;
import com.example.smarteurosupply.util.ImageUtils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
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

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Value("${spring.app.product-dir}")
    private String productDir;

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(productDir));
    }

    public Product create(Product product) {
        return productRepository.save(product);
    }

    @CacheEvict(value = "products", key = "#updated.id")
    public Product update(Product updated) {
        Product existing = productRepository.findById(updated.getId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        existing.setType(updated.getType());
        existing.setDescription(updated.getDescription());
        existing.setQuantity(updated.getQuantity());
        existing.setPrice(updated.getPrice());
        existing.setWeight(updated.getWeight());
        existing.setIsAvailable(updated.getIsAvailable());

        if (updated.getCategory() != null) existing.setCategory(updated.getCategory());
        if (updated.getFactories() != null) existing.setFactories(updated.getFactories());

        return productRepository.save(existing);
    }

    @CacheEvict(value = "products", key = "#productId")
    public void delete(Integer productId) {
        Path dir = Paths.get(productDir, String.valueOf(productId));
        try {
            ImageUtils.clearDirectory(dir);
            Files.deleteIfExists(dir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete product image", e);
        }
        productRepository.deleteById(productId);
    }

    @Cacheable(value = "products", key = "#id", unless = "#result == null")
    public ProductResponse findById(Integer id) {
        Product product = productRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        return productMapper.toDto(product);
    }

    public Page<Product> getAll(ProductFilter filter, Pageable pageable) {
        Specification<Product> spec = ProductSpecification.filterBy(filter);

        Sort sort = createSort(filter.getSortBy(), filter.getSortDirection());
        PageRequest pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        return productRepository.findAll(spec, pageRequest);
    }

    private Sort createSort(String sortBy, String sortDirection) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        String sortField = switch (sortBy != null ? sortBy : "type") {
            case "price" -> "price";
            case "quantity" -> "quantity";
            case "weight" -> "weight";
            case "category.type" -> "category.type";
            default -> "type";
        };

        return Sort.by(direction, sortField);
    }

    public String saveImage(MultipartFile image, int productId, String baseUrl) throws IOException {
        Path dir = Paths.get(productDir, String.valueOf(productId));
        Files.createDirectories(dir);

        ImageUtils.saveImage(image, dir.toString(), "image");

        String filename = ImageUtils.getImageFilename(dir.toString(), "image");
        return filename == null ? null : baseUrl + filename;
    }

    public String getImageUrl(int productId, String baseUrl) throws IOException {
        Path dir = Paths.get(productDir, String.valueOf(productId));
        String filename = ImageUtils.getImageFilename(dir.toString(), "image");
        return filename == null ? null : baseUrl + filename;
    }

    public void deleteImage(int productId) {
        Path dir = Paths.get(productDir, String.valueOf(productId));
        try {
            ImageUtils.clearDirectory(dir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete product image", e);
        }
    }

}
