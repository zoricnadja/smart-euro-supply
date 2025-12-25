package com.example.smarteurosupply.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Vehicle {
    int id;
    String licensePlate;
    float weightLimit;
    List<String> images;
    VehicleModel model;
    VehicleLocation location;
}
