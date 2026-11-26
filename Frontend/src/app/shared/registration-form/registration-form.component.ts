import {Component, EventEmitter, Input, Output} from '@angular/core';
import {FormControl, FormGroup, Validators} from "@angular/forms";
import {AuthService} from "../../auth/auth.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
    selector: 'app-registration-form',
    standalone: false,
    templateUrl: './registration-form.component.html',
    styleUrl: './registration-form.component.css'
})
export class RegistrationFormComponent {
    @Input() submitLabel = 'Create manager';
    @Input() requirePasswordChange = true;
    @Output() success = new EventEmitter<void>();
    @Output() error = new EventEmitter<string>();

    form = new FormGroup({
        firstName: new FormControl('', Validators.required),
        lastName: new FormControl('', Validators.required),
        email: new FormControl('', [Validators.required, Validators.email]),
        password: new FormControl('', [Validators.required, Validators.minLength(8)]),
    });

    selectedFile: File | null = null;
    imageError: string | null = null;

    isPasswordVisible = false;
    passwordFieldType: 'password' | 'text' = 'password';

    constructor(private snackBar: MatSnackBar,
                private authService: AuthService) {}

    onFileSelected(event: Event) {
        const input = event.target as HTMLInputElement;
        this.selectedFile = input.files?.[0] ?? null;
    }

    togglePasswordVisibility() {
        this.isPasswordVisible = !this.isPasswordVisible;
        this.passwordFieldType = this.isPasswordVisible ? 'text' : 'password';
    }

    submit() {
        this.imageError = null;

        if (this.form.invalid || !this.selectedFile) {
            this.form.markAllAsTouched();
            if (!this.selectedFile) this.imageError = 'Profile image is required.';
            return;
        }

        const formData = new FormData();
        formData.append('firstName', this.form.value.firstName!);
        formData.append('lastName', this.form.value.lastName!);
        formData.append('email', this.form.value.email!);
        formData.append('password', this.form.value.password!);
        formData.append('profileImage', this.selectedFile!);

        this.authService.registerManager(formData).subscribe({
            next: () => {
                this.success.emit()
                this.snackBar.open('Successfully registered user!', 'Close', {
                    duration: 2000,
                    panelClass: ['snackbar-custom']
                });
            },
            error: (err) => this.error.emit(err.message || 'Registration failed')
        });
    }
}
