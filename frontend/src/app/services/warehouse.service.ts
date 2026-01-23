import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environment/environment';
import { Page } from '../models/page.model';
import { Sector, Warehouse, WarehouseBasicInfo } from '../models/warehouse.model';


@Injectable({ providedIn: 'root' })
export class WarehouseService {

  constructor(private http: HttpClient) {}

  createWarehouse(formData: FormData): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/warehouses`, formData);
  }

  updateWarehouse(warehouse: WarehouseBasicInfo): Observable<Warehouse> {
    return this.http.put<Warehouse>(`${environment.apiUrl}/warehouses`, warehouse);
  }

  updateWarehouseImages(warehouseId: number, formData: FormData): Observable<Warehouse> {
    return this.http.put<Warehouse>(`${environment.apiUrl}/warehouses/${warehouseId}/images`, formData);
  }

  getWarehouses(page: number, size: number): Observable<Page<Warehouse>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<Warehouse>>(`${environment.apiUrl}/warehouses`, { params });
  }

  getWarehouseById(id: number): Observable<Warehouse> {
    return this.http.get<Warehouse>(`${environment.apiUrl}/warehouses/${id}`);
  }

  deleteWarehouse(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/warehouses/${id}`);
  }

  addSector(sector: Sector, warehouseId: number): Observable<Warehouse> {
    return this.http.post<Warehouse>(`${environment.apiUrl}/warehouses/${warehouseId}/sectors`, sector);
  }
  
  updateSector(sector: Sector, warehouseId: number): Observable<Sector> {
    return this.http.put<Sector>(`${environment.apiUrl}/warehouses/${warehouseId}}/sectors`, sector);
  }
  
  deleteSector(sectorId: number, warehouseId: number): Observable<Warehouse> {
    return this.http.delete<Warehouse>(`${environment.apiUrl}/warehouses/${warehouseId}/sectors/${sectorId}`);
  }
}
