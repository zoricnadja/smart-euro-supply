package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.Sector;
import com.example.smarteurosupply.repository.SectorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SectorService {
    private final SectorRepository sectorRepository;

    public Sector add(Sector sector) {
        return sectorRepository.save(sector);
    }

    public Sector update(Sector sector) {
        sectorRepository.findById(sector.getId()).orElseThrow(() -> new IllegalArgumentException("Sector not found"));
        return sectorRepository.save(sector);
    }

    public void delete(int sectorId) {
        sectorRepository.deleteById(sectorId);
    }
}
