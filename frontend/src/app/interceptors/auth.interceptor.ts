import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoginRequest, User, UserTokenState } from '../models/user.model';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  intercept(request: HttpRequest<LoginRequest | User | null>, next: HttpHandler): Observable<HttpEvent<UserTokenState | User | null>> {
    if (request.url.includes('/auth/register') || request.url.includes('/auth/login')) {
      return next.handle(request);
    }
    const token = localStorage.getItem('jwt');
    
    if (token) {
      const cloned = request.clone({
        headers: request.headers.set('Authorization', `Bearer ${token}`)
      });
      return next.handle(cloned);
    }
    
    return next.handle(request);
  }
}