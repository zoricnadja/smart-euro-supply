package com.example.smarteurosupply.dto.vehicle;

import lombok.Data;

import java.util.List;

@Data
public class UpdatedVehicleDTO {
    int id;
    String licensePlate;
    float weightLimit;
    private List<String> images;
    int modelId;
    String modelName;
    int brandId;
    String brandName;
}
