import { City, Country, Location } from "./address.model";

export interface Warehouse {
    id?: number;
    name: string;
    address: string;
    country: Country;
    city: City;
    longitude: number;
    latitude: number;
    sectors: Sector[];
    imageUrls: string[];
}

export interface Sector {
    id?: number;
    name: string;
    description: string;
    lastMeasuredTemperature: number;
    temperatureSetpoint: number;
}