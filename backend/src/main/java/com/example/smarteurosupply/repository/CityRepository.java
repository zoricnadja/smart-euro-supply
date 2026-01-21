package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.City;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CityRepository extends JpaRepository<City,Integer> {
    Page<City> findAllByCountry_Id(int countryId, Pageable pageable);
}
