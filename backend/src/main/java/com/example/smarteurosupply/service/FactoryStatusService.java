package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.FactoryStatus;
import com.example.smarteurosupply.repository.FactoryStatusRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FactoryStatusService {
    private final FactoryStatusRepository factoryStatusRepository;

    @Transactional
    public List<Integer> markInactiveFactories(LocalDateTime thresholdTime) {
        List<FactoryStatus> factoryStatuses = factoryStatusRepository.findByIsUpTrueAndLastHealthcheckBeforeOrIsUpTrueAndLastHealthcheckIsNull(thresholdTime);

        for (FactoryStatus status : factoryStatuses) {
            status.setIsUp(false);
            status.setLastHealthcheck(LocalDateTime.now());
        }

        factoryStatusRepository.saveAll(factoryStatuses);

        return factoryStatuses.stream().map(FactoryStatus::getId).toList();
    }
}
