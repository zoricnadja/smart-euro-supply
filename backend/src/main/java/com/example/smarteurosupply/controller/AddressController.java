package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.CityDTO;
import com.example.smarteurosupply.dto.CountryDTO;
import com.example.smarteurosupply.mapper.CityMapper;
import com.example.smarteurosupply.mapper.CountryMapper;
import com.example.smarteurosupply.service.AddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final CityMapper cityMapper;
    private final CountryMapper countryMapper;

    @GetMapping(value = "/cities", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CityDTO>> getCities(Pageable pageable, @RequestParam int countryId) {
        return ResponseEntity.ok(addressService.findCities(pageable, countryId).map(cityMapper::toDto));
    }

    @GetMapping(value = "/countries", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Page<CountryDTO>> getCountries(Pageable pageable) {
        return ResponseEntity.ok(addressService.findCountries(pageable).map(countryMapper::toDto));
    }
}
