
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environment/environment';


@Injectable({ providedIn: 'root' })
export class WarehouseService {
  constructor(private http: HttpClient) {}

  createWarehouse(formData: FormData): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/warehouses`, formData);
  }

  updateWarehouse(formData: FormData): Observable<void> {
    return this.http.put<void>(`${environment.apiUrl}/warehouses`, formData);
  }
}
