import { City, Country } from './address.model';

export interface Factory extends FactoryBasicInfo {
  imageUrls: string[];
}

export interface FactoryBasicInfo {
  id?: number;
  name: string;
  address: string;
  country: Country;
  city: City;
  longitude: number;
  latitude: number;
}

export interface FactoryFilters {
  search?: string;
  countryIds?: number[];
  cityIds?: number[];
  sortBy?: 'name' | 'country.name' | 'city.name';
  sortDirection?: 'asc' | 'desc';
}

export interface FactoryStatus {
  id: number;
  isUp: boolean;
}
