package com.example.smarteurosupply.dto.factory;

import com.example.smarteurosupply.dto.CityDTO;
import com.example.smarteurosupply.dto.CountryDTO;
import lombok.Data;

@Data
public class UpdateFactoryRequest {
    private int id;
    private String name;
    private String address;
    private CityDTO city;
    private CountryDTO country;
    private Double longitude;
    private Double latitude;
}

