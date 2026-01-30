package com.example.smarteurosupply.dto.factory;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class FactoryFilter {
    private String search;
    private List<Long> countryIds;
    private List<Long> cityIds;
    private String sortBy;
    private String sortDirection;
}

