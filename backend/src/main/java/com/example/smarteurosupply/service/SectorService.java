package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.Sector;
import com.example.smarteurosupply.model.Warehouse;
import com.example.smarteurosupply.repository.SectorRepository;
import com.example.smarteurosupply.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SectorService {
    private final SectorRepository sectorRepository;
    private final WarehouseRepository warehouseRepository;

    public Warehouse add(Sector sector, int warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new IllegalArgumentException("Warehouse with id: " + warehouseId + " does not exist"));
        sector = sectorRepository.save(sector);
        warehouse.getSectors().add(sector);
        return warehouseRepository.save(warehouse);
    }

    public Sector update(Sector sector, int warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        Sector oldSector = sectorRepository.findById(sector.getId()).orElseThrow(() -> new IllegalArgumentException("Sector not found"));
        if(!warehouse.getSectors().contains(oldSector))
            throw new IllegalArgumentException(String.format("Sector %s not in Warehouse %s", oldSector.getId(), warehouseId));
        return sectorRepository.save(sector);
    }

    //todo: is there simpler way
    public Warehouse delete(int sectorId, int warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElseThrow(() -> new IllegalArgumentException("Warehouse not found"));
        Sector sector = sectorRepository.findById(sectorId).orElseThrow(() -> new IllegalArgumentException("Sector not found"));
        warehouse.getSectors().remove(sector);
        sectorRepository.deleteById(sectorId);
        return warehouseRepository.save(warehouse);
    }
}
