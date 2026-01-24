
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Country, City, CountryCityFilterData } from '../models/address.model';
import { environment } from '../../environment/environment';
import { Page } from '../models/page.model';


@Injectable({ providedIn: 'root' })
export class AddressService {

  constructor(private http: HttpClient) {}

  getCountries(): Observable<Country[]> {
    return this.http.get<Country[]>(`${environment.apiUrl}/address/countries`);
  }

  getCities(countryId: number): Observable<City[]> {
    const params = new HttpParams().set('countryId', countryId);
    return this.http.get<City[]>(`${environment.apiUrl}/address/cities`, { params });
  }

  getCountriesAndCities(): Observable<CountryCityFilterData> {
    return this.http.get<CountryCityFilterData>(`${environment.apiUrl}/address/filter`);
  }
}
