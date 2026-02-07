package com.example.smarteurosupply.model;

import com.example.smarteurosupply.model.user.User;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Integer id;

    String name;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    @Enumerated(EnumType.STRING)
    CompanyStatus status;

    String address;

    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;

    @ManyToOne
    @JoinColumn(name = "cuntry_id")
    private Country country;

    private float latitude;
    private float longitude;
    private String denialReason;

    @Version
    private Integer version;
}
