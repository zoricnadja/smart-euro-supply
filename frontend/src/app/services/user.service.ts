import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { Router } from '@angular/router';
import { environment } from '../../environment/environment';
import { User } from '../models/user.model';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private baseUrl = environment.apiUrl;
  user: User | null = null;

  constructor(private httpClient: HttpClient, private router: Router) { }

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
//<img [src]="baseUrl + '/images/' + currentUser.username" alt="Profile picture">

  getUserById(id: number): Observable<User> {
    return this.httpClient.get<User>(this.baseUrl + "/users/" + id)
  }

}
