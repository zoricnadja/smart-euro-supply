package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.CountryDTO;
import com.example.smarteurosupply.model.Country;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CountryMapper {
    private final ModelMapper modelMapper;

    public CountryDTO toDto(Country country) {
        return modelMapper.map(country, CountryDTO.class);
    }

    public Country toCountry(CountryDTO dto){
        return modelMapper.map(dto, Country.class);
    }
}