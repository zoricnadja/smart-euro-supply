import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environment/environment';
import { Page } from '../models/page.model';
import { Factory, FactoryBasicInfo, FactoryFilters, FactoryStatus } from '../models/factory.model';

@Injectable({ providedIn: 'root' })
export class FactoryService {
  private readonly http = inject(HttpClient);

  createFactory(formData: FormData): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/factories`, formData);
  }

  updateFactory(factory: FactoryBasicInfo): Observable<Factory> {
    return this.http.put<Factory>(`${environment.apiUrl}/factories`, factory);
  }

  updateFactoryImages(factoryId: number, formData: FormData): Observable<Factory> {
    return this.http.put<Factory>(`${environment.apiUrl}/factories/${factoryId}/images`, formData);
  }

  getFactories(page: number, size: number, filters?: FactoryFilters): Observable<Page<Factory>> {
    let params = new HttpParams().set('page', page.toString()).set('size', size.toString());

    if (filters) {
      if (filters.search) params = params.set('search', filters.search);

      if (filters.countryIds?.length) {
        filters.countryIds.forEach((id) => (params = params.append('countryIds', id.toString())));
      }

      if (filters.cityIds?.length) {
        filters.cityIds.forEach((id) => (params = params.append('cityIds', id.toString())));
      }

      if (filters.sortBy) params = params.set('sortBy', filters.sortBy);
      if (filters.sortDirection) params = params.set('sortDirection', filters.sortDirection);
    }

    return this.http.get<Page<Factory>>(`${environment.apiUrl}/factories`, { params });
  }

  getFactoryById(id: number): Observable<Factory> {
    return this.http.get<Factory>(`${environment.apiUrl}/factories/${id}`);
  }

  getFactoryStatusById(id: number): Observable<FactoryStatus> {
    return this.http.get<FactoryStatus>(`${environment.apiUrl}/factories/${id}/status`);
  }

  deleteFactory(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/factories/${id}`);
  }
}
