package com.example.smarteurosupply.dto.warehouse;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemperaturePointDTO {
    private OffsetDateTime time;
    private Double value;
}
