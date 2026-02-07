package com.example.smarteurosupply.dto.vehicle;

import lombok.Data;

@Data
public class GetVehicleLocationDTO {
    private Integer id;
    private Float longitude;
    private Float latitude;
}
