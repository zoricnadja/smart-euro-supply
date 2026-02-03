package com.example.smarteurosupply.repository.warehouse;

import com.example.smarteurosupply.model.warehouse.SectorStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SectorStatusRepository extends JpaRepository<SectorStatus,Integer> {
    List<SectorStatus> findByIsUpTrueAndLastHealthcheckBeforeOrIsUpTrueAndLastHealthcheckIsNull(LocalDateTime time);
}