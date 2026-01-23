import { Injectable } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {environment} from '../../environment/environment';

@Injectable({
  providedIn: 'root',
})
export class CompanyService {
  constructor(private http: HttpClient) {}

  createCompany(formData: FormData): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/companies`, formData);
  }
}
