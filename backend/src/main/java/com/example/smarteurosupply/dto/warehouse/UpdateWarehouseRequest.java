package com.example.smarteurosupply.dto.warehouse;

import com.example.smarteurosupply.dto.CityDTO;
import com.example.smarteurosupply.dto.CountryDTO;
import lombok.Data;

import java.util.List;

@Data
public class UpdateWarehouseRequest {
    private int id;
    private String name;
    private String address;
    private CityDTO city;
    private CountryDTO country;
    private Double longitude;
    private Double latitude;
    //todo think about modifying
    private List<CreateSectorRequest> sectors;
//    private List<String> images;
}
