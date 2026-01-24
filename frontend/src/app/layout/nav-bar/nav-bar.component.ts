import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-nav-bar',
  standalone: false,
  templateUrl: './nav-bar.component.html',
})
export class NavBarComponent {
  isModalOpen = false;
  
  constructor(
    private router: Router,
    private userService: UserService,
    private authService: AuthService
  ) { }

  get isLoggedIn(): boolean {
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
