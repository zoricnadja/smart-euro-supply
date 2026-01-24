package com.example.smarteurosupply.dto.warehouse;

import lombok.Data;
import lombok.Builder;
import java.util.List;

@Data
@Builder
public class WarehouseFilter {
    private String search;
    private List<Long> countryIds;
    private List<Long> cityIds;
    private String sortBy;
    private String sortDirection;
}