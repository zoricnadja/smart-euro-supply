package com.example.smarteurosupply.dto.company;

import com.example.smarteurosupply.dto.CityDTO;
import com.example.smarteurosupply.dto.CountryDTO;
import com.example.smarteurosupply.model.CompanyStatus;
import lombok.Data;

import java.util.List;

@Data
public class CompanyResponse {
    private int id;
    private String name;
    private String address;
    private CityDTO city;
    private CountryDTO country;
    private Double longitude;
    private Double latitude;
    private CompanyStatus status;
    private List<String> imageUrls;
    private List<String> proofUrls;
    private Long ownerId;
    private String ownerUsername;
    private String ownerEmail;
    private String denialReason;
}
