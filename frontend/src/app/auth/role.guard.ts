
// role.guard.ts
import { Injectable } from '@angular/core';
import { CanActivate, Router, UrlTree, ActivatedRouteSnapshot } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({ providedIn: 'root' })
export class RoleGuard implements CanActivate {
  constructor(private router: Router, private auth: AuthService) {}

  canActivate(route: ActivatedRouteSnapshot): boolean | UrlTree {
    const allowed = route.data['roles'] as string[] | undefined; 

    if (!allowed || allowed.length === 0) {
      return true;
    }

    const userRoles = this.auth.getRoles();
    const hasRole = allowed.some(r => userRoles.includes(r));
    return hasRole ? true : this.router.createUrlTree(['/forbidden']);
  }
}
