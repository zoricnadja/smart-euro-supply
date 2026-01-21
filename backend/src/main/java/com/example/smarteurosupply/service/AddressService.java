package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.City;
import com.example.smarteurosupply.model.Country;
import com.example.smarteurosupply.repository.CityRepository;
import com.example.smarteurosupply.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;

    public Page<City> findCities(Pageable pageable, int countryId) {
        return cityRepository.findAllByCountry_Id(countryId, pageable);
    }

    public Page<Country> findCountries(Pageable pageable) {
        return countryRepository.findAll(pageable);
    }
}
