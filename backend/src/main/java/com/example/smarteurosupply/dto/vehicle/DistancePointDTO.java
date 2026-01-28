package com.example.smarteurosupply.dto.vehicle;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
public class DistancePointDTO {
    private OffsetDateTime time;
    private Double distance;
}
