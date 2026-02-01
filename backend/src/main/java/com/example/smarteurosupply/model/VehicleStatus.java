package com.example.smarteurosupply.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
public class VehicleStatus {
    @Id
    private Integer Id;

    private Boolean isUp = false;

    private LocalDateTime lastHealthcheck;
}
