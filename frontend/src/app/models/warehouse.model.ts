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