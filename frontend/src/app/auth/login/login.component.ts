import { Component } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { LoginRequest } from '../../models/user.model';
import { AuthService } from '../../services/auth.service';
import { UserService } from '../../services/user.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-login',
  standalone: false,
  templateUrl: './login.component.html',
  styleUrl: '../../../styles.scss',
})
export class LoginComponent {
  loginForm: FormGroup;
  user : LoginRequest = {
    username: '',
    password: '',
  }

  constructor(
    private authService: AuthService,
    private userService: UserService,
    private snackBar: MatSnackBar,
    private router: Router) {
      this.loginForm =new FormGroup({
        username: new FormControl('', [Validators.required]),
        password: new FormControl('', [Validators.required])
    });
  }

  onSubmit() {
    if(!this.loginForm.valid)
      return;
    this.user.username = this.loginForm.value.username;
    this.user.password = this.loginForm.value.password;
    this.authService.login(this.user).subscribe({
      next: () => {
        console.log('Token:', localStorage.getItem('jwt'));
        this.userService.getMyInfo().subscribe(_ => {
          this.router.navigate(['']);
        }
        );
      },
      error:(error) => {
          this.snackBar.open(error.error.message, "Close", { duration: 3000 });
      }});
  }
}
