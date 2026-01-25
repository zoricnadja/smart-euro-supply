package com.example.smarteurosupply.dto.company;

import com.example.smarteurosupply.model.CompanyStatus;
import lombok.Data;

@Data
public class CreatedCompanyDTO {
    int id;
    CompanyStatus status;
    String name;
    String address;
    int cityId;
    float longitude;
    float latitude;
}
