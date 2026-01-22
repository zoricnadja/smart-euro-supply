import { Injectable } from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from '../../environment/environment';
import {VehicleBrand, VehicleModel} from '../models/vehicle.model';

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
}
