package com.example.smarteurosupply.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "factory_status")
public class FactoryStatus {
    @Id
    private Integer Id;

    private Boolean isUp = false;

    private LocalDateTime lastHealthcheck;
}
