package com.example.smarteurosupply.dto.warehouse;

import lombok.Data;

@Data
public class UpdateSectorRequest {
    private int id;
    private String name;
    private String description;
    private float temperatureSetpoint;
}
