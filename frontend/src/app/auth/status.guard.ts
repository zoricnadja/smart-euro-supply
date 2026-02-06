import { Injectable, inject } from '@angular/core';
import { CanActivate, Router, RouterStateSnapshot, UrlTree, ActivatedRouteSnapshot } from '@angular/router';
import { UserService } from '../services/user.service';

@Injectable({ providedIn: 'root' })
export class StatusGuard implements CanActivate {
  private readonly router = inject(Router);
  private readonly userService = inject(UserService);

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean | UrlTree {
    const user = this.userService.currentUser;

    if (!user) return true;

    if (user.status === 'ACTIVE') {
      return true;
    } else if (user.status === 'PASSWORD_CHANGE_REQUIRED') {
      return this.router.createUrlTree(['/change-password'], { queryParams: { returnUrl: state.url } });
    }
    return this.router.createUrlTree(['/forbidden']);
  }
}

