package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.VehicleBrand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleBrandRepository extends JpaRepository<VehicleBrand,Integer> {
}

