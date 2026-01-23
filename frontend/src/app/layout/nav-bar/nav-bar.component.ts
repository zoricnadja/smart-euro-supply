import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { MatDialog } from '@angular/material/dialog';
import { LoginComponent } from '../../auth/login/login.component';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-nav-bar',
  standalone: false,
  templateUrl: './nav-bar.component.html',
})
export class NavBarComponent {
  isModalOpen = false;
  
  constructor(
    private dialog: MatDialog,
    private router: Router,
    private userService: UserService,
    private authService: AuthService
  ) {
    console.log('usao')

  }

  get isLoggedIn(): boolean {
    console.log('usao')

    return !!this.userService.currentUser;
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
