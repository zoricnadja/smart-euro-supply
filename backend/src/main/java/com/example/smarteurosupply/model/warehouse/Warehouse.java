package com.example.smarteurosupply.model.warehouse;

import com.example.smarteurosupply.model.BaseEntity;
import com.example.smarteurosupply.model.City;
import com.example.smarteurosupply.model.Country;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "warehouses")
public class Warehouse extends BaseEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String address;
    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;
    @ManyToOne
    @JoinColumn(name = "country_id")
    private Country country;
    private Double latitude;
    private Double longitude;
    @OneToMany(cascade = {CascadeType.PERSIST,  CascadeType.REMOVE})
    @JoinColumn(name = "warehouse_id")
    private List<Sector> sectors = new ArrayList<>();
    @Version
    private Integer version;
}