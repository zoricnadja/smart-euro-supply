package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.City;
import com.example.smarteurosupply.model.Country;
import com.example.smarteurosupply.repository.CityRepository;
import com.example.smarteurosupply.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j  // Add this
@Service
@RequiredArgsConstructor
public class AddressService {
    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;

    @Cacheable("countries")
    public List<Country> findCountries() {
        return countryRepository.findAll();
    }

    @Cacheable(value = "cities-by-country", key = "#countryId")
    public List<City> findCitiesByCountry(int countryId) {
        return cityRepository.findAllByCountry_Id(countryId);
    }

    @Cacheable("cities")
    public List<City> findCities() {
        return cityRepository.findAll();
    }
}