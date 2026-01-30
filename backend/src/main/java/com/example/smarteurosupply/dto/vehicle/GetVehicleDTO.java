package com.example.smarteurosupply.dto.vehicle;

import lombok.Data;

import java.util.List;

@Data
public class GetVehicleDTO {
    private int id;
    private String licensePlate;
    private float weightLimit;
    private List<String> imageUrls;

    private int modelId;
    private String modelName;
    private int brandId;
    private String brandName;

    private Float longitude;
    private Float latitude;
}
