import { Component } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { AuthService } from '../../auth/auth.service';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-register',
  standalone: false,
  templateUrl: './register.component.html',
  styleUrl: '../login/login.component.css',//'./register.component.css'
})
export class RegisterComponent {
  registerForm = new FormGroup({
    firstName: new FormControl('', Validators.required),
    lastName: new FormControl('', Validators.required),
    email: new FormControl('', [Validators.required, Validators.email]),
    password: new FormControl('', [Validators.required, Validators.minLength(8)]),
  });

  selectedFile: File | null = null;
  imageError: string | null = null;
  errorMessage: string | null = null;
  successMessage: string | null = null;
  isPasswordVisible = false;
  passwordFieldType: 'password' | 'text' = 'password';
 
  constructor(private auth: AuthService) {}

  togglePasswordVisibility() {
    this.isPasswordVisible = !this.isPasswordVisible;
    this.passwordFieldType = this.isPasswordVisible ? 'text' : 'password';
  }

  onFileSelected(e: Event) {
    const input = e.target as HTMLInputElement;
    this.selectedFile = input.files && input.files.length > 0 ? input.files[0] : null;
  }

  register() {
    this.imageError = null;
    this.errorMessage = null;
    this.successMessage = null;

    
    if (this.registerForm.invalid || !this.selectedFile) {
      this.registerForm.markAllAsTouched();

      if (!this.selectedFile) {
        this.imageError = 'Profile image is required.';
      } else {
        this.errorMessage = 'Please fill in all required fields.';
      }

      return;
    }

    const formData = new FormData();
    formData.append('firstName', this.registerForm.value.firstName!);
    formData.append('lastName', this.registerForm.value.lastName!);
    formData.append('email', this.registerForm.value.email!);
    formData.append('password', this.registerForm.value.password!);

    if (this.selectedFile) {
      formData.append('profileImage', this.selectedFile);
    }

    this.auth.register(formData).subscribe({
      next: () => {
        this.errorMessage = null;
        this.successMessage = 'Registration successful. Please check your email to activate your account.';
        this.registerForm.reset();
        this.selectedFile = null;
      },
      error: () => {
        this.successMessage = null;
        this.errorMessage = 'Registration failed. Please try again.';
      }
    });
  }
}
