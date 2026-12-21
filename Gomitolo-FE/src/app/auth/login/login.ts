import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth-service';
import { LoginRequest } from '../../models/login-request';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  // DEPENDENCY INJECTION

  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  // COMPONENT STATE

  // Track the login request status
  readonly isLoading = signal(false);

  // Store authentication error messages
  readonly errorMessage = signal('');

  // Control password visibility
  readonly showPassword = signal(false);

  // LOGIN FORM

  readonly loginForm = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.pattern(/\S/)]],

    password: ['', [Validators.required, Validators.pattern(/\S/)]],
  });

  // PASSWORD VISIBILITY

  // Toggle password visibility
  togglePassword(): void {
    this.showPassword.update((value) => !value);
  }

  // FORM SUBMISSION

  // Submit the login form
  onSubmit(): void {
    // Prevent multiple simultaneous requests
    if (this.isLoading()) {
      return;
    }

    // Clear previous error messages
    this.errorMessage.set('');

    // Stop submission if the form is invalid
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    // Retrieve form values
    const formValues = this.loginForm.getRawValue();

    // Build the authentication request
    const request: LoginRequest = {
      username: formValues.username.trim(),
      password: formValues.password,
    };

    // Start the authentication request
    this.isLoading.set(true);

    this.authService
      .login(request)
      .pipe(
        // Reset the loading state when the request terminates
        finalize(() => this.isLoading.set(false)),
      )
      .subscribe({
        next: (response) => {
          // Clear credentials after successful authentication
          this.loginForm.reset();

          // Restore password visibility
          this.showPassword.set(false);

          if (response.role === 'ADMIN') {
            this.router.navigate(['/home']);
          } else {
            this.router.navigate(['/profile']);
          }
        },

        error: (error) => {
          // Display the backend error or a fallback message
          this.errorMessage.set(error.error?.msg || 'Si è verificato un errore durante il login.');
        },
      });
  }
}
