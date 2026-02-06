package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.product.*;
import com.example.smarteurosupply.mapper.ProductMapper;
import com.example.smarteurosupply.model.product.Product;
import com.example.smarteurosupply.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER', 'BUYER')")
    public Page<ProductResponse> getProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<Integer> categoryIds,
            @RequestParam(required = false) List<Integer> factoryIds,
            @RequestParam(required = false) Boolean isAvailable,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "type") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            Pageable pageable
    ) {
        ProductFilter filter = ProductFilter.builder()
                .search(search)
                .categoryIds(categoryIds)
                .factoryIds(factoryIds)
                .isAvailable(isAvailable)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        return productService.getAll(filter, pageable)
                .map(productMapper::toDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Integer id, HttpServletRequest request) throws IOException {
        ProductResponse response = productService.findById(id);

        String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/products/" + id + "/";
        response.setImageUrl(productService.getImage(id, url));

        return ResponseEntity.ok(response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<ProductResponse> create(
            HttpServletRequest request,
            @Valid @RequestPart("data") CreateProductRequest dto,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws IOException {
        Product product = productMapper.toProduct(dto);
        product = productService.create(product);

        ProductResponse response = productMapper.toDto(product);

        if (image != null && !image.isEmpty()) {
            String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/products/" + product.getId() + "/";
            response.setImageUrl(productService.saveImage(image, product.getId(), url));
        }

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<ProductResponse> update(@Valid @RequestBody UpdateProductRequest dto, HttpServletRequest request) throws IOException {
        Product product = productMapper.toProduct(dto);
        product = productService.update(product);
        ProductResponse response = productMapper.toDto(product);

        String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/products/" + response.getId() + "/";
        response.setImageUrl(productService.getImage(response.getId(), url));

        return ResponseEntity.ok(response);
    }

    @PutMapping(value = "/{productId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<ProductResponse> updateImage(
            @PathVariable Integer productId,
            @RequestPart("newImage") List<MultipartFile> newImages,
            @RequestPart("imageToDelete") List<String> imagesToDelete,
            HttpServletRequest request
    ) throws IOException {
        ProductResponse response = productService.findById(productId);

        String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/products/" + productId + "/";
        response.setImageUrl(productService.updateImage(productId, newImages, imagesToDelete, url));

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<Void> delete(@PathVariable Integer productId) throws IOException {
        productService.delete(productId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    @GetMapping("/{id}/production-stats")
    public ResponseEntity<List<QuantityPointDTO>> getQuantityStats(
            @PathVariable String id,
            @RequestParam String factoryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return ResponseEntity.ok(productService.getQuantityStats(id, factoryId, from, to));
    }
}
