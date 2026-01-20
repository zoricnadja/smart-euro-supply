package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.CityDTO;
import com.example.smarteurosupply.model.City;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CityMapper {
    private final ModelMapper modelMapper;

    public CityDTO toDto(City city) {
        return modelMapper.map(city, CityDTO.class);
    }

    public City toCity(CityDTO dto){
        return modelMapper.map(dto, City.class);
    }
}