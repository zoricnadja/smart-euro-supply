package com.example.smarteurosupply.dto.vehicle;

import lombok.Data;

import java.io.Serializable;

@Data
public class GetVehicleBrandDTO implements Serializable {
    int id;
    String name;
}
