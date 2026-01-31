package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.warehouse.CreateSectorRequest;
import com.example.smarteurosupply.dto.warehouse.UpdateSectorRequest;
import com.example.smarteurosupply.dto.warehouse.SectorResponse;
import com.example.smarteurosupply.model.warehouse.Sector;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SectorMapper {
    private final ModelMapper modelMapper;

    public SectorResponse toDto(Sector sector) {
        return modelMapper.map(sector, SectorResponse.class);
    }

    public Sector toSector(CreateSectorRequest dto){
        return modelMapper.map(dto, Sector.class);
    }

    public Sector toSector(UpdateSectorRequest dto){
        return modelMapper.map(dto, Sector.class);
    }
}