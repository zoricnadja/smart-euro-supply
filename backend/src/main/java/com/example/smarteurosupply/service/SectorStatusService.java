package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.warehouse.GetSectorStatusDTO;
import com.example.smarteurosupply.model.warehouse.SectorStatus;
import com.example.smarteurosupply.repository.warehouse.SectorStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SectorStatusService {
    private final SectorStatusRepository sectorStatusRepository;

    @Transactional
    public List<Integer> markInactiveSectors(LocalDateTime thresholdTime) {
        List<SectorStatus> sectorStatuses = sectorStatusRepository.findByIsUpTrueAndLastHealthcheckBeforeOrIsUpTrueAndLastHealthcheckIsNull(thresholdTime);

        for (SectorStatus status : sectorStatuses) {
            status.setIsUp(false);
        }

        sectorStatusRepository.saveAll(sectorStatuses);

        return sectorStatuses.stream().map(SectorStatus::getId).toList();
    }

    @Transactional(readOnly = true)
    public GetSectorStatusDTO getSectorStatus(Integer id) {

        SectorStatus status = sectorStatusRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SectorStatus not found for id: " + id));

        GetSectorStatusDTO dto = new GetSectorStatusDTO();
        dto.setSectorStatusId(status.getId());
        dto.setIsUp(status.getIsUp());

        return dto;
    }
}
