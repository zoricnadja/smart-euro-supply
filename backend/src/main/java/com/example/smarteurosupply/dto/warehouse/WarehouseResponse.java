package com.example.smarteurosupply.dto.warehouse;

import com.example.smarteurosupply.dto.CityDTO;
import com.example.smarteurosupply.dto.CountryDTO;
import lombok.Data;

import java.util.List;

@Data
public class WarehouseResponse {
    private int id;
    private String name;
    private String address;
    private CityDTO city;
    private CountryDTO country;
    private Double longitude;
    private Double latitude;
    private List<SectorResponse> sectors;
    private List<String> imageUrls;
}
