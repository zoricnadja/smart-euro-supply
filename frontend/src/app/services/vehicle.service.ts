import { Injectable } from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from '../../environment/environment';
import {
  VehicleBrand,
  VehicleModel,
  Vehicle,
  VehicleFilters,
  DistancePoint,
  VehicleStatus, VehicleLocation
} from '../models/vehicle.model';
import { Page } from '../models/page.model';

@Injectable({
  providedIn: 'root',
})
export class VehicleService {

  constructor(private http: HttpClient) {}

  getVehicleBrands(): Observable<VehicleBrand[]> {
    return this.http.get<VehicleBrand[]>(`${environment.apiUrl}/vehicles/brands`);
  }

  getVehicleModels(brandId:number): Observable<VehicleModel[]> {
    return this.http.get<VehicleModel[]>(`${environment.apiUrl}/vehicles/models/`+brandId);
  }

  createVehicle(formData: FormData): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/vehicles`, formData);
  }

  getVehicles(page: number, size: number, filters?: VehicleFilters): Observable<Page<Vehicle>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filters) {
      if (filters.search) {
        params = params.set('search', filters.search);
      }
      if (filters.modelIds && filters.modelIds.length > 0) {
        filters.modelIds.forEach(id => {
          params = params.append('modelIds', id.toString());
        });
      }
      if (filters.brandIds && filters.brandIds.length > 0) {
        filters.brandIds.forEach(id => {
          params = params.append('brandIds', id.toString());
        });
      }
      if (filters.minWeightLimit !== undefined) {
        params = params.set('minWeightLimit', filters.minWeightLimit.toString());
      }
      if (filters.maxWeightLimit !== undefined) {
        params = params.set('maxWeightLimit', filters.maxWeightLimit.toString());
      }
      if (filters.sortBy) {
        params = params.set('sortBy', filters.sortBy);
      }
      if (filters.sortDirection) {
        params = params.set('sortDirection', filters.sortDirection);
      }
    }

    return this.http.get<Page<Vehicle>>(`${environment.apiUrl}/vehicles`, { params });
  }

  getVehicleById(id: number): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${environment.apiUrl}/vehicles/${id}`);
  }

  getVehicleStatusById(id: number): Observable<VehicleStatus> {
    return this.http.get<VehicleStatus>(`${environment.apiUrl}/vehicle-statuses/${id}`);
  }

  getVehicleLocationById(id: number): Observable<VehicleLocation> {
    return this.http.get<VehicleLocation>(`${environment.apiUrl}/vehicle-locations/${id}`);
  }

  deleteVehicle(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/vehicles/${id}`);
  }

  updateVehicleImages(vehicleId: number, formData: FormData): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${environment.apiUrl}/vehicles/${vehicleId}/images`, formData);
  }

  updateVehicle(vehicle: Vehicle, vehicleId: number | undefined): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${environment.apiUrl}/vehicles/`+vehicleId, vehicle);
  }

  getDistanceData(vehicleId: number, from: string, to: string): Observable<DistancePoint[]> {
    const params = new HttpParams()
      .set('from', from)
      .set('to', to);
    return this.http.get<DistancePoint[]>(`${environment.apiUrl}/vehicles/${vehicleId}/distance-stats`, { params });
  }
}
