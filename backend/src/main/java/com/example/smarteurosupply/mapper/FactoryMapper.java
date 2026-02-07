package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.factory.CreateFactoryRequest;
import com.example.smarteurosupply.dto.factory.FactoryResponse;
import com.example.smarteurosupply.dto.factory.UpdateFactoryRequest;
import com.example.smarteurosupply.model.City;
import com.example.smarteurosupply.model.Country;
import com.example.smarteurosupply.model.Factory;
import com.example.smarteurosupply.repository.CityRepository;
import com.example.smarteurosupply.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FactoryMapper {
    private final ModelMapper modelMapper;
    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;

    public FactoryResponse toDto(Factory factory) {
        return modelMapper.map(factory, FactoryResponse.class);
    }

    public Factory toFactory(CreateFactoryRequest dto) {
        Country country = countryRepository.findById(dto.getCountryId())
                .orElseThrow(() -> new IllegalArgumentException("Country not found with id " + dto.getCountryId()));
        City city = cityRepository.findById(dto.getCityId())
                .orElseThrow(() -> new IllegalArgumentException("City not found with id " + dto.getCityId()));
        if (!country.getId().equals(city.getCountry().getId())) {
            throw new IllegalArgumentException("City does not belong to country");
        }

        Factory factory = new Factory();
        factory.setCountry(country);
        factory.setCity(city);
        factory.setName(dto.getName());
        factory.setAddress(dto.getAddress());
        factory.setLatitude(dto.getLatitude());
        factory.setLongitude(dto.getLongitude());
        return factory;
    }

    public Factory toFactory(UpdateFactoryRequest dto) {
        return modelMapper.map(dto, Factory.class);
    }
}

