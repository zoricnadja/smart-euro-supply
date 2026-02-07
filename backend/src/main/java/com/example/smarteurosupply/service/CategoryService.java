package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.product.Category;
import com.example.smarteurosupply.repository.product.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @CacheEvict(value = "categories", key = "'allCategories'")
    public Category create(Category category) {
        return categoryRepository.save(category);
    }

    @Cacheable(value = "categories", key = "'allCategories'")
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    @Cacheable(value = "categories", key = "#id")
    public Category findById(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }
}

