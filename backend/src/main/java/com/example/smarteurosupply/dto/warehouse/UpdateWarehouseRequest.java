package com.example.smarteurosupply.dto.warehouse;

import com.example.smarteurosupply.dto.CityDTO;
import com.example.smarteurosupply.dto.CountryDTO;
import com.example.smarteurosupply.dto.LocationDTO;
import lombok.Data;

import java.util.List;

@Data
public class UpdateWarehouseRequest {
    private int id;
    private String name;
    private String address;
    private CityDTO city;
    private CountryDTO country;
    private LocationDTO location;
    //todo think about modifying
    private List<CreateSectorRequest> sectors;
//    private List<String> images;
}
