package com.example.smarteurosupply.dto.vehicle;

import lombok.Data;

@Data
public class GetVehicleStatusDTO {
    Integer vehicleId;
    Integer vehicleStatusId;
    Boolean isUp;
}
