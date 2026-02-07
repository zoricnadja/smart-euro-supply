export interface Country {
  id: number;
  name: string;
}

export interface City {
  id: number;
  name: string;
  countryId: number;
}

export interface Location {
  latitude: number;
  longitude: number;
}

export interface CountryCityFilterData {
  cities: City[],
  countries: Country[]
}