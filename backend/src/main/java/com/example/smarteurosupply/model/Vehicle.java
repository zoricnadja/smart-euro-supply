package com.example.smarteurosupply.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;
    String licensePlate;
    float weightLimit;
    @ManyToOne
    VehicleModel model;
    @OneToOne
    VehicleLocation location;
    @OneToOne
    VehicleStatus status;
    @Version
    private Integer version;
}
