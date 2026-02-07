import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { UserService } from '../../services/user.service';

export interface MenuItem {
    path: string;
    label: string;
    roles: string[] | true;
}

@Component({
  selector: 'app-nav-bar',
  standalone: false,
  templateUrl: './nav-bar.component.html',
})
export class NavBarComponent {
  isModalOpen = false;
  
  menuItems: MenuItem[] = [
    { path: '/warehouses', label: 'WAREHOUSES', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/companies', label: 'COMPANIES', roles: ['BUYER'] },
    { path: '/companies', label: 'COMPANY REQUESTS', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/vehicles', label: 'VEHICLES', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/factories', label: 'FACTORIES', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/products', label: 'PRODUCTS', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/orders', label: 'ORDERS', roles: ['BUYER'] },
    { path: '/orders/new', label: 'PRODUCTS', roles: ['BUYER'] },
  ];

  constructor(
    private router: Router,
    private userService: UserService,
    private authService: AuthService
  ) { }

  get isLoggedIn(): boolean {
    return !!this.userService.currentUser;
  }

  hasRole(requiredRoles: string[] | true): boolean {
    if (requiredRoles == true) return true;
    if (!this.userService.currentUser) return false;
    return requiredRoles.includes(this.userService.currentUser.role);
  }

  openLoginPage(): void {
    this.router.navigate(['/login'])
  }
  
  toggleModal() {
    this.isModalOpen = !this.isModalOpen;
  }

  closeModal() {
    this.isModalOpen = false;
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['']);
  }
}
