package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.VehicleLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleLocationRepository extends JpaRepository<VehicleLocation,Integer> {
}
