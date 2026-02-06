package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.factory.*;
import com.example.smarteurosupply.dto.product.ProductResponse;
import com.example.smarteurosupply.mapper.FactoryMapper;
import com.example.smarteurosupply.mapper.FactoryStatusMapper;
import com.example.smarteurosupply.mapper.ProductMapper;
import com.example.smarteurosupply.model.Factory;
import com.example.smarteurosupply.service.FactoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/factories")
@RequiredArgsConstructor
@Slf4j
public class FactoryController {
    private final FactoryService factoryService;
    private final FactoryMapper factoryMapper;
    private final FactoryStatusMapper factoryStatusMapper;
    private final ProductMapper productMapper;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public Page<FactoryResponse> getFactories(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<Long> countryIds,
            @RequestParam(required = false) List<Long> cityIds,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            Pageable pageable
    ) {
        FactoryFilter filter = FactoryFilter.builder()
                .search(search)
                .countryIds(countryIds)
                .cityIds(cityIds)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        return factoryService.getAll(filter, pageable)
                .map(factoryMapper::toDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactoryResponse> getFactoryById(@PathVariable Integer id, HttpServletRequest request) throws IOException {
        FactoryResponse response = factoryService.findById(id);
        String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/factories/" + id + "/";
        response.setImageUrls(factoryService.getImages(id, url));
        return ResponseEntity.ok(response);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<FactoryResponse> createFactory(
            HttpServletRequest request,
            @Valid @RequestPart("data") CreateFactoryRequest dto,
            @RequestPart(value = "images", required = false) List<MultipartFile> images
    ) throws IOException {
        Factory factory = factoryMapper.toFactory(dto);
        factory = factoryService.createFactory(factory);

        FactoryResponse response = factoryMapper.toDto(factory);
        String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/factories/" + factory.getId() + "/";
        response.setImageUrls(factoryService.saveImages(images, response.getId(), url));
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<FactoryResponse> updateFactory(@Valid @RequestBody UpdateFactoryRequest dto, HttpServletRequest request) throws IOException {
        Factory factory = factoryMapper.toFactory(dto);
        factory = factoryService.updateFactory(factory);
        FactoryResponse response = factoryMapper.toDto(factory);

        String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/factories/" + response.getId() + "/";
        response.setImageUrls(factoryService.getImages(response.getId(), url));

        return ResponseEntity.ok(response);
    }

    @PutMapping(value = "/{factoryId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FactoryResponse> updateFactoryImages(
            @PathVariable Integer factoryId,
            @RequestPart(value = "newImages", required = false) List<MultipartFile> newImages,
            @RequestPart(value = "imagesToDelete", required = false) List<String> imagesToDelete,
            HttpServletRequest request
    ) throws IOException {
        FactoryResponse response = factoryService.findById(factoryId);
        String url = request.getScheme() + "://" + request.getServerName() + "/api/v1/files/factories/" + factoryId + "/";
        response.setImageUrls(factoryService.updateImages(factoryId, newImages, imagesToDelete, url));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{factoryId}")
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<Void> deleteFactory(@PathVariable int factoryId) throws IOException {
        factoryService.deleteFactory(factoryId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{factoryId}/status")
    public ResponseEntity<FactoryStatusResponse> getFactoryStatus(@PathVariable Integer factoryId) {
        FactoryStatusResponse status = factoryStatusMapper.toDto(factoryService.getFactoryStatus(factoryId));
        return ResponseEntity.ok(status);
    }

    @GetMapping("/{factoryId}/products")
    public ResponseEntity<Page<ProductResponse>> getFactoryProducts(@PathVariable Integer factoryId, Pageable pageable) {
        Page<ProductResponse> products = factoryService.getFactoryProducts(factoryId, pageable).map(productMapper::toDto);
        return ResponseEntity.ok(products);
    }
}
