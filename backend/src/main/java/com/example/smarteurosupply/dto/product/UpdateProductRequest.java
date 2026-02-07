package com.example.smarteurosupply.dto.product;

import lombok.Data;

import java.util.List;

@Data
public class UpdateProductRequest {
    private Integer id;
    private String type;
    private String description;
    private Integer quantity;
    private Double price;
    private Double weight;
    private Boolean isAvailable;
    private Integer categoryId;
    private List<Integer> factoryIds;
}
