package com.example.smarteurosupply.model.product;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Quantity {
    @Id
    private Integer id;

    private Integer value;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private Product product;
}
