import { Component } from '@angular/core';
import { UserService } from '../../services/user.service';

export interface MenuItem {
    path: string;
    label: string;
    roles: string[] | true;
}

@Component({
  selector: 'app-menu',
  standalone: false,
  templateUrl: './menu.component.html',
  styleUrl: './menu.component.scss'
})
export class MenuComponent {
  menuItems: MenuItem[] = [
    { path: '/', label: 'HOME', roles: true },
    { path: '/warehouses', label: 'WAREHOUSES', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/companies', label: 'COMPANIES', roles: ['BUYER'] },
    { path: '/companies', label: 'COMPANY REQUESTS', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/vehicles', label: 'VEHICLES', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/factories', label: 'FACTORIES', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/products', label: 'PRODUCTS', roles: ['MANAGER', 'SUPER_MANAGER'] },
    { path: '/managers', label: 'MANAGERS', roles: ['SUPER_MANAGER'] },
    { path: '/orders', label: 'ORDERS', roles: ['BUYER'] },
    { path: '/orders/new', label: 'PRODUCTS', roles: ['BUYER'] },
  ];
  constructor(private userService: UserService){  }

  hasRole(requiredRoles: string[] | true): boolean {
    if (requiredRoles == true) return true;
    if (!this.userService.currentUser) return false;
    return requiredRoles.includes(this.userService.currentUser.role);
  }
}
