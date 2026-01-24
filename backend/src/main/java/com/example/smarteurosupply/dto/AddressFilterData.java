package com.example.smarteurosupply.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressFilterData {
    private List<CityDTO> cities;
    private List<CountryDTO> countries;
}
