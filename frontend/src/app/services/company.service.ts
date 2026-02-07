import { Injectable } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from '../../environment/environment';
import {Page} from '../models/page.model';

@Injectable({
  providedIn: 'root',
})
export class CompanyService {
  constructor(private http: HttpClient) {}

  createCompany(formData: FormData): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/companies`, formData);
  }

  getPendingCompanies(page: number, size: number): Observable<Page<any>> {
    return this.http.get<Page<any>>(`${environment.apiUrl}/companies?pending=true&page=${page}&size=${size}`);
  }

  getActiveCompanies(page: number, size: number): Observable<Page<any>> {
    return this.http.get<Page<any>>(`${environment.apiUrl}/companies?pending=false&page=${page}&size=${size}`);
  }

  getAllCompanies(page: number, size: number): Observable<Page<any>> {
    return this.http.get<Page<any>>(`${environment.apiUrl}/companies?page=${page}&size=${size}`);
  }

  getCompanyById(id: number): Observable<any> {
    return this.http.get<any>(`${environment.apiUrl}/companies/${id}`);
  }

  reviewCompany(review: { companyId: number; approved: boolean; reason?: string }): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/companies/reviews`, review);
  }
}
