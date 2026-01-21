package com.example.smarteurosupply.dto.warehouse;

import lombok.Data;

@Data
public class CreateSectorRequest {
    private String name;
    private String description;
    private float temperatureSetpoint;
}
