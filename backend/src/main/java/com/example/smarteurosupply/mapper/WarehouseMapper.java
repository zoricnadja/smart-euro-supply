package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.warehouse.CreateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.UpdateWarehouseRequest;
import com.example.smarteurosupply.dto.warehouse.WarehouseResponse;
import com.example.smarteurosupply.model.City;
import com.example.smarteurosupply.model.Country;
import com.example.smarteurosupply.model.Warehouse;
import com.example.smarteurosupply.repository.CityRepository;
import com.example.smarteurosupply.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class WarehouseMapper {
    private final ModelMapper modelMapper;
    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;

    public WarehouseResponse toDto(Warehouse warehouse) {
        return modelMapper.map(warehouse, WarehouseResponse.class);
    }

    public Warehouse toWarehouse(CreateWarehouseRequest dto){
        Country country = countryRepository.findById(dto.getCountryId())
                .orElseThrow(() -> new IllegalArgumentException("Country not found with id " + dto.getCountryId()));
        City city = cityRepository.findById(dto.getCityId())
                .orElseThrow(() -> new IllegalArgumentException("City not found with id " + dto.getCityId()));
        if (country.getId() != city.getCountry().getId()) {
            throw new IllegalArgumentException("City does not belong to country");
        }
        log.error("Create Warehouse Response{}", dto);
        Warehouse warehouse = new Warehouse();
        warehouse.setCountry(country);
        warehouse.setCity(city);
        warehouse.setName(dto.getName());
        warehouse.setAddress(dto.getAddress());
        warehouse.setLatitude(dto.getLatitude());
        warehouse.setLongitude(dto.getLongitude());

        log.info("Create Warehouse Response{}", warehouse);
        return warehouse;
    }

    public Warehouse toWarehouse(UpdateWarehouseRequest dto){
        return modelMapper.map(dto, Warehouse.class);
    }
}