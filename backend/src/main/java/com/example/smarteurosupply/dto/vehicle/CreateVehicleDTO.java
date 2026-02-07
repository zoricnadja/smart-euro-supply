package com.example.smarteurosupply.dto.vehicle;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

@Data
public class CreateVehicleDTO {
    @NotBlank(message = "License plate cannot be empty")
    private String licensePlate;

    @NotNull(message = "Weight limit is required")
    @Positive(message = "Weight limit must be a positive number")
    private float weightLimit;

    @NotNull(message = "Model ID is required")
    private int modelId;
}
