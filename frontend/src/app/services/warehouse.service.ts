import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environment/environment';
import { Page } from '../models/page.model';
import { Sector, SectorStatus, TemperaturePoint, Warehouse, WarehouseBasicInfo, WarehouseFilters } from '../models/warehouse.model';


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

  getWarehouses(
    page: number, 
    size: number, 
    filters?: WarehouseFilters
  ): Observable<Page<Warehouse>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (filters) {
      if (filters.search) {
        params = params.set('search', filters.search);
      }
      if (filters.countryIds && filters.countryIds.length > 0) {
        filters.countryIds.forEach(id => {
          params = params.append('countryIds', id.toString());
        });
      }
      if (filters.cityIds && filters.cityIds.length > 0) {
        filters.cityIds.forEach(id => {
          params = params.append('cityIds', id.toString());
        });
      }
      if (filters.sortBy) {
        params = params.set('sortBy', filters.sortBy);
      }
      if (filters.sortDirection) {
        params = params.set('sortDirection', filters.sortDirection);
      }
    }

    return this.http.get<Page<Warehouse>>(`${environment.apiUrl}/warehouses`, { params });
  }

  getWarehouseById(id: number): Observable<Warehouse> {
    return this.http.get<Warehouse>(`${environment.apiUrl}/warehouses/${id}`);
  }

  getSectorStatusById(id: number): Observable<SectorStatus> {
      return this.http.get<SectorStatus>(`${environment.apiUrl}/sector-statuses/${id}`);
    }

  deleteWarehouse(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/warehouses/${id}`);
  }

  addSector(sector: Sector, warehouseId: number): Observable<Warehouse> {
    return this.http.post<Warehouse>(`${environment.apiUrl}/warehouses/${warehouseId}/sectors`, sector);
  }
  
  updateSector(sector: Sector, warehouseId: number): Observable<Warehouse> {
    return this.http.put<Warehouse>(`${environment.apiUrl}/warehouses/${warehouseId}/sectors`, sector);
  }
  
  deleteSector(sectorId: number, warehouseId: number): Observable<Warehouse> {
    return this.http.delete<Warehouse>(`${environment.apiUrl}/warehouses/${warehouseId}/sectors/${sectorId}`);
  }

  getSectorTemperatureData(sectorId: number, from: string, to: string): Observable<TemperaturePoint[]> {
    const params = new HttpParams()
      .set('from', from)
      .set('to', to);
    return this.http.get<TemperaturePoint[]>(`${environment.apiUrl}/warehouses/temperature-stats/${sectorId}`, { params });
  }
}
