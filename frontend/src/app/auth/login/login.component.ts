import { Component } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { LoginRequest } from '../../models/user.model';
import { AuthService } from '../../services/auth.service';
import { UserService } from '../../services/user.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-login',
  standalone: false,
  templateUrl: './login.component.html',
})
export class LoginComponent {
  loginForm: FormGroup;
  user : LoginRequest = {
    username: '',
    password: '',
  }

  returnUrl = ''

  constructor(
    private authService: AuthService,
    private userService: UserService,
    private snackBar: MatSnackBar,
    private router: Router,
    private route: ActivatedRoute) {
      this.loginForm =new FormGroup({
        username: new FormControl('', [Validators.required]),
        password: new FormControl('', [Validators.required])
      });
      this.returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') || '/';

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
          this.router.navigateByUrl(this.returnUrl);
        }
        );
      },
      error:(error) => {
        console.log(error)
          this.snackBar.open(error.error, "Close", { panelClass: 'error-snackbar' });
      }});
  }
}
