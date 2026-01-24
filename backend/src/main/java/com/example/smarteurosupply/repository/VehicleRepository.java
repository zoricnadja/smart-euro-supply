package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle,Integer>, JpaSpecificationExecutor<Vehicle> {
}
