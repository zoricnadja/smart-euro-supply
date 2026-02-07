package com.example.smarteurosupply.repository.warehouse;

import com.example.smarteurosupply.model.warehouse.Temperature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TemperatureRepository extends JpaRepository<Temperature, Integer> {
}
