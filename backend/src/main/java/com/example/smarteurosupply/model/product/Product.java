package com.example.smarteurosupply.model.product;

import com.example.smarteurosupply.model.BaseEntity;
import com.example.smarteurosupply.model.Factory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String type;
    private String description;

    @OneToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "quantity_id")
    private Quantity quantity;
    private Double price;
    private Double weight;
    private Boolean isAvailable;

    @ManyToOne
    private Category category;

    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "product_id")
    private List<Factory> factories = new ArrayList<>();

    @Version
    private Integer version;
}



