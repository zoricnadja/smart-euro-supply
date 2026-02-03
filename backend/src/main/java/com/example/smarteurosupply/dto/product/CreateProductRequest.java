package com.example.smarteurosupply.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequest {

    @NotBlank(message = "Type is required")
    @Size(min = 2, max = 120, message = "Type must be between 2 and 120 characters")
    private String type;

    @Size(max = 1000, message = "Description can be up to 1000 characters")
    private String description;

    @NotNull(message = "Quantity is required")
    @PositiveOrZero(message = "Quantity must be >= 0")
    private Integer quantity;

    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price must be >= 0")
    private Double price;

    @NotNull(message = "Weight is required")
    @PositiveOrZero(message = "Weight must be >= 0")
    private Double weight;

    @NotNull(message = "Availability is required")
    private Boolean isAvailable;

    @NotNull(message = "Category is required")
    private Integer categoryId;

    @NotEmpty(message = "At least one factory must be specified")
    private List<Integer> factoryIds;
}
