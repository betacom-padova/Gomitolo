import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { catchError, finalize, of, switchMap } from 'rxjs';
import { Location } from '@angular/common';

import { AuthService } from '../../services/auth-service';
import { LoginRequest } from '../../models/login-request';
import { CartService } from '../../services/cart-service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login {
  // DEPENDENCY INJECTION

  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly location = inject(Location);
  private readonly cartService = inject(CartService);

  // COMPONENT STATE

  // Track the login request status
  readonly isLoading = signal(false);

  // Store authentication error messages
  readonly errorMessage = signal('');

  // Control password visibility
  readonly showPassword = signal(false);

  readonly successMessage = signal('');

  // LOGIN FORM

  readonly loginForm = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.pattern(/\S/)]],

    password: ['', [Validators.required, Validators.pattern(/\S/)]],
  });

  // Retrieve the registration result
  constructor() {
    const state = this.location.getState() as {
      registrationSuccess?: boolean;
    } | null;

    if (state?.registrationSuccess) {
      this.successMessage.set(
        'Registrazione completata correttamente. Ora puoi effettuare il login.',
      );

      // Clear the registration flag from browser history
      this.location.replaceState('/login');
    }
  }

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
    
    this.successMessage.set('');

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
        next: () => {
          // Clear sensitive form data
          this.loginForm.reset();
          this.showPassword.set(false);

          // Redirect the authenticated user to the profile page
          this.router.navigate(['/profile']);
        },

        error: (error) => {
          // Display the backend error or a fallback message
          this.errorMessage.set(error.error?.msg || 'Si è verificato un errore durante il login.');
        },
      });
  }
}
