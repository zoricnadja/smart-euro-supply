import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-change-password',
  standalone: false,
  templateUrl: './change-password.component.html',
  styleUrl: './change-password.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChangePasswordComponent {
  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);
  private readonly snackBar = inject(MatSnackBar);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly saving = signal(false);
  readonly userStatus = signal<string>(this.userService.currentUser?.status ?? 'UNKNOWN');

  readonly form = new FormGroup({
    currentPassword: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    newPassword: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.minLength(8)] }),
    confirmPassword: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });

  submit(): void {
    if (this.form.invalid) return;

    const { currentPassword, newPassword, confirmPassword } = this.form.getRawValue();
    if (newPassword !== confirmPassword) {
      this.snackBar.open('Passwords do not match.', 'Close', { panelClass: 'error-snackbar' });
      return;
    }

    this.saving.set(true);
    this.userService.changePassword(currentPassword, newPassword).subscribe({
        next: () => {
          this.saving.set(false);
          this.snackBar.open('Password updated.', 'Close', { panelClass: 'success-snackbar' });
          this.authService.logout()

          // this.authService.login({ username: this.userService.currentUser!.username, password: newPassword }).subscribe({
          //   next: () => {
          //     this.userService.getMyInfo().subscribe({
          //       next: () => {
          //         const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') || '/';
          //         this.router.navigateByUrl(returnUrl);
          //       },
          //       error: (error) => {
          //         console.log(error)
          //         this.snackBar.open(error.error, "Close", { panelClass: 'error-snackbar' });
          //       },
          //     });
          //   },
          //   error: (error) => {
          //     console.log(error)
          //     this.snackBar.open(error.error, "Close", { panelClass: 'error-snackbar' });
          //   },
          // })
        },
        error: (err) => {
          this.saving.set(false);
          const msg = err?.error?.message || err?.error || 'Password change failed.';
          this.snackBar.open(msg, 'Close', { panelClass: 'error-snackbar' });
        },
      });
  }
}
