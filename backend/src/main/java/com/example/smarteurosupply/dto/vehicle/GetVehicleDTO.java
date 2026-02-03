package com.example.smarteurosupply.dto.vehicle;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class GetVehicleDTO implements Serializable {
    private int id;
    private String licensePlate;
    private float weightLimit;
    private List<String> imageUrls;

    private int modelId;
    private String modelName;
    private int brandId;
    private String brandName;

    private Integer statusId;
    private Integer locationId;
}
