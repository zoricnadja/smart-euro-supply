package com.example.smarteurosupply.dto.vehicle;

import lombok.Data;

import java.io.Serializable;

@Data
public class GetVehicleModelDTO implements Serializable {
    int id;
    String name;
}
