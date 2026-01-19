package com.example.smarteurosupply.dto.vehicle;

import lombok.Data;

import java.util.List;

@Data
public class CreateVehicleDTO {
    String licensePlate;
    float weightLimit;
    private List<String> images;
    int modelId;
}
