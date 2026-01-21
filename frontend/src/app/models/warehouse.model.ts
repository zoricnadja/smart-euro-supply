import { City, Country, Location } from "./address.model";

export interface Warehouse {
    id: number;
    name: string;
    address: string;
    country: Country;
    city: City;
    location: Location;
    sectors: Sector[];
    imageUrls: string[];
}

export interface Sector {
    id: number;
    name: string;
    description: string;
    lastMeasuredTemperature: number;
    temperatureSetpoint: number;
}