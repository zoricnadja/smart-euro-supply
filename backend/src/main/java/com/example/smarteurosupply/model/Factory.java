package com.example.smarteurosupply.model;

import com.example.smarteurosupply.model.product.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "factories", indexes = {
        @Index(name = "idx_factory_name", columnList = "name"),
        @Index(name = "idx_factory_city", columnList = "city_id"),
        @Index(name = "idx_factory_country", columnList = "country_id")
})
public class Factory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String address;

    @ManyToMany(mappedBy = "factories")
    private Set<Product> products = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;

    @ManyToOne
    @JoinColumn(name = "country_id")
    private Country country;

    private Double latitude;
    private Double longitude;

    @OneToOne(mappedBy = "factory", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE})
    private FactoryStatus status;

    @Version
    private Integer version;
}
