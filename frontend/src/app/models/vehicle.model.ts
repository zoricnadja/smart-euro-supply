import {City, Country} from './address.model';
import {Sector} from './warehouse.model';

export interface VehicleBrand{
  id:number;
  name: string;
}
export interface VehicleModel{
  id:number;
  name: string;
}

export interface Vehicle extends VehicleBasicInfo{
  imageUrls: string[];
}

export interface VehicleBasicInfo {
  id?: number;
  licensePlate: string;
  weightLimit: number;
  modelId: number;
  modelName: string;
  brandId: number;
  brandName: string;
  statusId?: number;
  locationId?: number;
}

export interface VehicleFilters {
  search?: string;
  modelIds?: number[];
  brandIds?: number[];
  minWeightLimit?: number;
  maxWeightLimit?: number;
  sortBy?: 'licensePlate' | 'brand.name' | 'model.name';
  sortDirection?: 'asc' | 'desc';
}

export interface DistancePoint {
  time: string;
  distance: number;
}

export interface VehicleStatus{
  vehicleStatusId: number;
  isUp: boolean;
}

export interface VehicleLocation{
  id: number;
  longitude: number;
  latitude: number;
}
