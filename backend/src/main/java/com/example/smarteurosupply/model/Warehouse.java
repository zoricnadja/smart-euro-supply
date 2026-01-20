package com.example.smarteurosupply.model;

import jakarta.persistence.*;

import java.util.List;

public class Warehouse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String address;
    private City city;
    private Country country;
    private Location location;
    @OneToMany
    private List<Sector> sectors;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "warehouse_images", joinColumns = @JoinColumn(name = "vehicle_id"))
    @Column(name = "image_url")
    private List<String> images;
}
