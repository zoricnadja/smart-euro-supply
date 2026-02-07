package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.category.CategoryResponse;
import com.example.smarteurosupply.dto.category.CreateCategoryRequest;
import com.example.smarteurosupply.mapper.CategoryMapper;
import com.example.smarteurosupply.model.product.Category;
import com.example.smarteurosupply.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('SUPER_MANAGER', 'MANAGER')")
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CreateCategoryRequest request) {
        Category category = new Category();
        category.setType(request.getType());
        category = categoryService.create(category);
        return new ResponseEntity<>(categoryMapper.toResponse(category), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Iterable<CategoryResponse>> getAll() {
        List<Category> categories = categoryService.getAll();
        return ResponseEntity.ok(categories.stream().map(categoryMapper::toResponse).toList());
    }
}
