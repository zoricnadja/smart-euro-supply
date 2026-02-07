package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.CategoryDTO;
import com.example.smarteurosupply.dto.product.CreateProductRequest;
import com.example.smarteurosupply.dto.product.ProductResponse;
import com.example.smarteurosupply.dto.product.UpdateProductRequest;
import com.example.smarteurosupply.dto.factory.FactoryResponse;
import com.example.smarteurosupply.model.product.Category;
import com.example.smarteurosupply.model.Factory;
import com.example.smarteurosupply.model.product.Product;
import com.example.smarteurosupply.model.product.Quantity;
import com.example.smarteurosupply.repository.product.CategoryRepository;
import com.example.smarteurosupply.repository.FactoryRepository;
import com.example.smarteurosupply.repository.product.QuantityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    private final QuantityRepository quantityRepository;
    private final CategoryRepository categoryRepository;
    private final FactoryRepository factoryRepository;

    public Product toProduct(CreateProductRequest dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id " + dto.getCategoryId()));

        Set<Factory> factories = dto.getFactoryIds().stream()
                .map(id -> factoryRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Factory not found with id " + id)))
                .collect(Collectors.toSet());

        Product product = new Product();
        product.setType(dto.getType());
        product.setDescription(dto.getDescription());

        Quantity quantity = new Quantity();
        quantity.setValue(dto.getQuantity());

        quantity.setProduct(product);
        product.setQuantity(quantity);

        product.setPrice(dto.getPrice());
        product.setWeight(dto.getWeight());
        product.setIsAvailable(dto.getIsAvailable());
        product.setCategory(category);
        product.setFactories(factories);
        return product;
    }

    public Product toProduct(UpdateProductRequest dto) {
        Quantity quantity = quantityRepository.findById(dto.getId()).orElseThrow(() -> new IllegalArgumentException("Quantity not found with id " + dto.getId()));
        quantity.setValue(dto.getQuantity());

        Product product = new Product();
        product.setId(dto.getId());
        product.setType(dto.getType());
        product.setDescription(dto.getDescription());

        product.setQuantity(quantity);

        product.setPrice(dto.getPrice());
        product.setWeight(dto.getWeight());
        product.setIsAvailable(dto.getIsAvailable());

        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found with id " + dto.getCategoryId()));
            product.setCategory(category);
        }

        if (dto.getFactoryIds() != null) {
            Set<Factory> factories = dto.getFactoryIds().stream()
                    .map(id -> factoryRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Factory not found with id " + id)))
                    .collect(Collectors.toSet());
            product.setFactories(factories);
        }

        return product;
    }

    public ProductResponse toDto(Product product) {
        ProductResponse dto = new ProductResponse();
        dto.setId(product.getId());
        dto.setType(product.getType());
        dto.setDescription(product.getDescription());
        dto.setQuantity(product.getQuantity().getValue());
        dto.setPrice(product.getPrice());
        dto.setWeight(product.getWeight());
        dto.setIsAvailable(product.getIsAvailable());

        if (product.getCategory() != null) {
            CategoryDTO categoryDTO = new CategoryDTO();
            categoryDTO.setId(product.getCategory().getId());
            categoryDTO.setType(product.getCategory().getType());
            dto.setCategory(categoryDTO);
        }

        if (product.getFactories() != null) {
            dto.setFactories(product.getFactories().stream().map(f -> {
                FactoryResponse fr = new FactoryResponse();
                fr.setId(f.getId());
                fr.setName(f.getName());
                fr.setAddress(f.getAddress());
                fr.setCity(null);
                fr.setCountry(null);
                fr.setLatitude(f.getLatitude());
                fr.setLongitude(f.getLongitude());
                fr.setImageUrls(null);
                return fr;
            }).toList());
        }

        return dto;
    }
}
