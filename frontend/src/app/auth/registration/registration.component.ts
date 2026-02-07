import { Component } from '@angular/core';
import { AbstractControl, FormControl, FormGroup, ValidationErrors, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ImageService } from '../../services/image.service';
import { ActivatedRoute, Router } from '@angular/router';
import {UserService} from '../../services/user.service';

@Component({
  selector: 'app-registration.component',
  standalone: false,
  templateUrl: './registration.component.html',
})
export class RegistrationComponent {
  registerForm: FormGroup;

  selectedFile: File | null = null;
  imagePreview: string | ArrayBuffer | null = null;
  uploadingPhoto = false;
  acceptedImageTypes = 'image/jpeg,image/png,image/gif';

  roleToRegister: string;

  constructor(
    private authService: AuthService,
    private userService: UserService,
    private snackBar: MatSnackBar,
    private imageService: ImageService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.registerForm = initializeForm();
    this.roleToRegister = this.route.snapshot.data['registerRole'] ?? 'BUYER';
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      const file = input.files[0];

      const validation = this.imageService.validateImageFile(file);
      if (!validation.isValid) {
        console.error(validation.error);
        return;
      }

      this.selectedFile = file;
      this.createImagePreview(file);
    }
  }

  createImagePreview(file: File) {
    this.imageService.fileToDataUrl(file).then(dataUrl => {
      const result = this.imageService.processImageData(dataUrl);
      this.imagePreview = result.dataUrl;
      this.registerForm!.patchValue({ image: result.dataUrl });
    });
  }

  removeImage() {
    this.selectedFile = null;
    this.imagePreview = null;
    this.registerForm!.patchValue({ image: '' });
  }

  onSubmit() {
    if (this.registerForm!.invalid) {
      console.log(this.registerForm!.errors);
      return;
    }

    const formData = new FormData();
    formData.append('data', new Blob([JSON.stringify({
      email: this.registerForm!.value.email,
      username: this.registerForm!.value.username,
      password: this.registerForm!.value.password,
      })], { type: 'application/json' }));
    formData.append('image', this.selectedFile ?? new Blob());
    console.log(formData);
    console.log(this.selectedFile?.bytes);
    if (this.roleToRegister !== 'MANAGER') {
      this.authService.register(formData).subscribe({
        next: () => {
          const ref = this.snackBar.open('Registration successful. Please activate your account via email.', 'Close', {panelClass: 'success-snackbar'});
          this.router.navigate(['']);
        },
        error: (errorMessage: string) => {
          this.snackBar.open(errorMessage, 'Close', {panelClass: 'error-snackbar'});
        }
      });
    } else if (this.roleToRegister === 'MANAGER') {
        this.userService.registerManager(formData).subscribe({
          next: () => {
            this.snackBar.open('Manager registered successfuly.', 'Close', { panelClass: 'success-snackbar' });
            this.router.navigate([this.roleToRegister === 'MANAGER' ? '/managers' : '/']);
          },
          error: (errorMessage: string) => {
            this.snackBar.open(errorMessage, 'Close', { panelClass: 'error-snackbar' });
          }
        });
    }
  }
}

export function initializeForm():FormGroup{
  return new FormGroup({
      email: new FormControl('', [Validators.required, Validators.email]),
      password: new FormControl('', [Validators.required, Validators.minLength(8)]),
      confirmPassword: new FormControl('', [Validators.required]),
      username: new FormControl('', Validators.required),
      image: new FormControl('', Validators.required),
    },
    {validators: passwordMatchValidator});
}

function passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
  const password = control.get('password')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;
  if (password !== confirmPassword) {
    return { passwordMismatch: true };
  }
  return null;
}
