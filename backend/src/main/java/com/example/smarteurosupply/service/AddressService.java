package com.example.smarteurosupply.service;

import com.example.smarteurosupply.dto.CityDTO;
import com.example.smarteurosupply.model.City;
import com.example.smarteurosupply.model.Country;
import com.example.smarteurosupply.repository.CityRepository;
import com.example.smarteurosupply.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;

    public List<City> findCitiesByCountry(int countryId) {
        return cityRepository.findAllByCountry_Id(countryId);
    }

    public List<Country> findCountries() {
        return countryRepository.findAll();
    }

    public List<City> findCities() {
        return cityRepository.findAll();
    }
}
