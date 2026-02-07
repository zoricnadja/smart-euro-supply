package com.example.smarteurosupply.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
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
@Table(name = "factory_status", indexes = {
        @Index(name = "idx_factory_last_healthcheck", columnList = "last_healthcheck"),
})
public class FactoryStatus {
    @Id
    private Integer Id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id")
    private Factory factory;

    private Boolean isUp = false;

    @Column(name = "last_healthcheck")
    private LocalDateTime lastHealthcheck;
}
