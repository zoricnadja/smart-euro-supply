import { City, Country, Location } from "./address.model";

export interface Warehouse extends WarehouseBasicInfo{
    sectors: Sector[];
    imageUrls: string[];
}

export interface WarehouseBasicInfo {
    id?: number;
    name: string;
    address: string;
    country: Country;
    city: City;
    longitude: number;
    latitude: number;
}

export interface Sector {
    id?: number;
    name: string;
    description: string;
    lastMeasuredTemperature?: number;
    temperatureSetpoint: number;
}

export interface WarehouseFilters {
  search?: string;
  countryIds?: number[];
  cityIds?: number[];
  sortBy?: 'name' | 'country.name' | 'city.name';
  sortDirection?: 'asc' | 'desc';
}

export interface TemperaturePoint {
    time: string;
    value: number;
}

export interface SectorStatus{
  sectorStatusId: number;
  isUp: boolean;
}