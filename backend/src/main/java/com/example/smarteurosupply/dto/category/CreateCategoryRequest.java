package com.example.smarteurosupply.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCategoryRequest {
    @NotBlank(message = "Type is required")
    @Size(min = 1, max = 120, message = "Type must be between 1 and 120 characters")
    private String type;
}

