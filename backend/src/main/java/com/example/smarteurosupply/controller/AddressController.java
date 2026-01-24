package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.AddressFilterData;
import com.example.smarteurosupply.dto.CityDTO;
import com.example.smarteurosupply.dto.CountryDTO;
import com.example.smarteurosupply.mapper.CityMapper;
import com.example.smarteurosupply.mapper.CountryMapper;
import com.example.smarteurosupply.service.AddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final CityMapper cityMapper;
    private final CountryMapper countryMapper;

    @GetMapping(value = "/cities", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CityDTO>> getCities(@RequestParam int countryId) {
        return ResponseEntity.ok(addressService.findCitiesByCountry(countryId).stream().map(cityMapper::toDto).toList());
    }

    @GetMapping(value = "/countries", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<CountryDTO>> getCountries() {
        return ResponseEntity.ok(addressService.findCountries().stream().map(countryMapper::toDto).toList());
    }

    @GetMapping(value = "/filter", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AddressFilterData> getFilterData() {
        List<CityDTO> cities = addressService.findCities().stream().map(cityMapper::toDto).toList();
        List<CountryDTO> countries = addressService.findCountries().stream().map(countryMapper::toDto).toList();
        return ResponseEntity.ok(new AddressFilterData(cities, countries));
    }
}
