package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.warehouse.SectorStatusDTO;
import com.example.smarteurosupply.service.SectorStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sector-statuses")
@RequiredArgsConstructor
public class SectorStatusController {

    private final SectorStatusService sectorStatusService;

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('MANAGER','SUPER_MANAGER')")
    public ResponseEntity<SectorStatusDTO> getSectorStatusById(@PathVariable Integer id){
        return ResponseEntity.ok(sectorStatusService.getSectorStatus(id));
    }
}
