package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface VehicleStatusRepository extends JpaRepository<VehicleStatus,Integer> {
    List<VehicleStatus> findByIsUpTrueAndLastHealthcheckBeforeOrIsUpTrueAndLastHealthcheckIsNull(LocalDateTime time);
}