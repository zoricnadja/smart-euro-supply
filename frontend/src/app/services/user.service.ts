import { Injectable } from '@angular/core';
import {HttpClient, HttpErrorResponse} from '@angular/common/http';
import {catchError, Observable, throwError} from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../environment/environment';
import { User } from '../models/user.model';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private baseUrl = environment.apiUrl;
  user: User | null = null;

  constructor(private httpClient: HttpClient) { }

  get currentUser(): User | null {
    const storedUser = localStorage.getItem("currentUser");
    if (storedUser) {
      this.user = JSON.parse(storedUser);
    }
    return this.user;
  }

  set currentUser(user: User | null) {
    this.user = user;
    localStorage.setItem("currentUser", JSON.stringify(this.user));
  }

  getMyInfo() {
    return this.httpClient.get<User>(this.baseUrl + "/users/whoami")
      .pipe(map(user => {
        this.currentUser = user;
        localStorage.setItem("currentUser", JSON.stringify(user));
      }));
  }

  registerManager(formData: FormData): Observable<User> {
    return this.httpClient.post<User>(this.baseUrl + "/users/managers", formData, { observe: 'response' }).pipe(
      map(response => response.body!),
      catchError((error: HttpErrorResponse) => {
        const errorMessage = error.error?.message || error.error || 'Registration failed';
        return throwError(() => errorMessage);
      })
    );
  }

  changePassword(currentPassword: string, newPassword:string): Observable<void> {
    return this.httpClient.post<void>(this.baseUrl + "/auth/change-password", { currentPassword, newPassword });
  }

  getAllManagers(): Observable<User[]> {
    return this.httpClient.get<User[]>(`${this.baseUrl}/users/managers`);
  }

  toggleSuspend(managerId: number): Observable<void> {
    return this.httpClient.put<void>(`${this.baseUrl}/users/managers/${managerId}/toggle-suspend`, {});
  }
}
