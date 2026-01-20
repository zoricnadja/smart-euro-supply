package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.LocationDTO;
import com.example.smarteurosupply.model.Location;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LocationMapper {
    private final ModelMapper modelMapper;

    public LocationDTO toDto(Location location) {
        return modelMapper.map(location, LocationDTO.class);
    }

    public Location toLocation(LocationDTO dto){
        return modelMapper.map(dto, Location.class);
    }
}