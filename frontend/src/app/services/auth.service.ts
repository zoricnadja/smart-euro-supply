import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { catchError, map, Observable, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { User, LoginRequest, UserTokenState } from '../models/user.model';
import { environment } from '../../environment/environment';
import { MatSnackBar } from '@angular/material/snack-bar';
import { UserService } from './user.service';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  constructor(private httpClient: HttpClient, 
    private userService: UserService,
    private router: Router, 
    private snackBar: MatSnackBar) { }

  private token : UserTokenState | null = null;
  private baseUrl = environment.apiUrl;

  register(formData: FormData): Observable<User> {
    const headers = new HttpHeaders()
      .set('X-Base-URL', environment.baseUrl);

    return this.httpClient.post<User>(this.baseUrl + "/auth/register", formData, {headers: headers, observe: 'response'}).pipe(
      map(response => response.body!),
      catchError((error: HttpErrorResponse) => {
        const errorMessage = error.error?.message || error.error || 'Registration failed';
        return throwError(() => errorMessage);
      })
    );
  }

  login(user:LoginRequest) {
    return this.httpClient.post<UserTokenState>(this.baseUrl + "/auth/login", user).pipe(
      map((response) => {
      this.token = response;
      console.log('Received token:', this.token);
      localStorage.setItem("jwt", response.accessToken);
      console.log('Stored token:', localStorage.getItem('jwt'));
      })
    );
  }

  logout() {
    this.userService.currentUser = null;
    localStorage.removeItem("currentUser");
    localStorage.removeItem("jwt");
    this.token = null;
    this.router.navigate(['/']);
    this.snackBar.open("Successful logout", "Close", { duration: 3000 });
  }

  isLoggedIn(): boolean {
    return this.userService.currentUser != null;
  }

  tokenIsPresent() {
    return this.token !== null && this.token.accessToken !== undefined && this.token.accessToken !== null;
  }

  getToken() {
    return this.token;
  }
}