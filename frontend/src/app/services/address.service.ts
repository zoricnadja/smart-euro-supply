
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Country, City } from '../models/address.model';
import { environment } from '../../environment/environment';
import { Page } from '../models/page.model';


@Injectable({ providedIn: 'root' })
export class AddressService {
  constructor(private http: HttpClient) {}

  getCountries(page: number, size: number): Observable<Page<Country>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<Country>>(`${environment.apiUrl}/address/countries`, { params });
  }

  getCities(countryId: number, page: number, size: number): Observable<Page<City>> {
    const params = new HttpParams().set('countryId', countryId).set('page', page).set('size', size);
    return this.http.get<Page<City>>(`${environment.apiUrl}/address/cities`, { params });
  }
}
