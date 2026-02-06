package com.example.smarteurosupply.model.warehouse;

import com.example.smarteurosupply.model.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "sectors")
public class Sector extends BaseEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String description;
    private float temperatureSetpoint;
    @OneToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "last_measured_temperature_id")
    private Temperature lastMeasuredTemperature;
    @Version
    private Integer version;
    @OneToOne
    SectorStatus status;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;
}
