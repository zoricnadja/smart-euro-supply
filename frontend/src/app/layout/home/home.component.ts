import { Component, OnInit } from '@angular/core';
import { User } from '../../models/user.model';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: false,
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent implements OnInit {
  currentUser: User | null = null;

  constructor(private userService: UserService, private authService: AuthService, private router: Router
  ) {
  }

  ngOnInit(): void {
    this.currentUser = this.userService.currentUser;
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['']);
  }
}
