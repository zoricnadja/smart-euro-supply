package com.example.smarteurosupply.dto.product;

import com.example.smarteurosupply.dto.CategoryDTO;
import com.example.smarteurosupply.dto.factory.FactoryResponse;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ProductResponse implements Serializable {
    private Integer id;
    private String type;
    private String description;
    private Integer quantity;
    private Double price;
    private Double weight;
    private Boolean isAvailable;

    private CategoryDTO category;
    private List<FactoryResponse> factories;

    private String imageUrl;
}
