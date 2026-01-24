package com.example.smarteurosupply.dto.vehicle;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class VehicleFilter {
    private String search;
    private List<Integer> brandIds;
    private List<Integer> modelIds;
    private String sortBy;
    private String sortDirection;
    private Float minWeightLimit;
    private Float maxWeightLimit;
}
