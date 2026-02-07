package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.CategoryDTO;
import com.example.smarteurosupply.dto.category.CategoryResponse;
import com.example.smarteurosupply.model.product.Category;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryMapper {

    private final ModelMapper modelMapper;

    public CategoryDTO toDto(Category category) {
        return modelMapper.map(category, CategoryDTO.class);
    }

    public CategoryResponse toResponse(Category category) {
        return modelMapper.map(category, CategoryResponse.class);
    }
}
