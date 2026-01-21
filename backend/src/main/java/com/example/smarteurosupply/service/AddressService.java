package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.City;
import com.example.smarteurosupply.model.Country;
import com.example.smarteurosupply.repository.CityRepository;
import com.example.smarteurosupply.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;

    public List<City> findCities(int countryId) {
        return cityRepository.findAllByCountry_Id(countryId);
    }

    public List<Country> findCountries() {
        return countryRepository.findAll();
    }
}
