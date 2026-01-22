package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.warehouse.*;
import com.example.smarteurosupply.mapper.SectorMapper;
import com.example.smarteurosupply.model.Sector;
import com.example.smarteurosupply.service.SectorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sectors")
@RequiredArgsConstructor
@Slf4j
public class WarehouseSectorController {
    private final SectorMapper sectorMapper;
    private final SectorService sectorService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('MANAGER')")
    public ResponseEntity<SectorResponse> addSector(@Valid @RequestPart("data") CreateSectorRequest dto) {
        Sector sector = sectorMapper.toSector(dto);
        sector = sectorService.add(sector);
        return new ResponseEntity<>(sectorMapper.toDto(sector), HttpStatus.CREATED);
    }

    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAuthority('MANAGER')")
    public ResponseEntity<SectorResponse> updateSector(@Valid @RequestBody UpdateSectorRequest updateSectorDTO) {
        Sector sector = sectorMapper.toSector(updateSectorDTO);
        sector = sectorService.update(sector);
        return ResponseEntity.ok(sectorMapper.toDto(sector));
    }

    @DeleteMapping(value = "/{sectorId}")
    @PreAuthorize("hasAuthority('MANAGER')")
    public ResponseEntity<Void> deleteSector(@PathVariable int sectorId) {
        sectorService.delete(sectorId);
        return ResponseEntity.noContent().build();
    }
}
