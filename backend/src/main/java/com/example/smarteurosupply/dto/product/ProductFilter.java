package com.example.smarteurosupply.dto.product;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ProductFilter {
    private String search;
    private List<Integer> categoryIds;
    private List<Integer> factoryIds;
    private Boolean isAvailable;
    private Double minPrice;
    private Double maxPrice;
    private String sortBy;
    private String sortDirection;
}
