package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.FactoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FactoryStatusRepository extends JpaRepository<FactoryStatus,Integer> {
    List<FactoryStatus> findByIsUpTrueAndLastHealthcheckBeforeOrIsUpTrueAndLastHealthcheckIsNull(LocalDateTime time);
}
