import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Router, RouterLink } from '@angular/router';

import { AuthService } from '../../services/auth-service';
import { RegisterRequest } from '../../models/register-request';
import { passwordMatchValidator } from '../../validators/password-match';

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  // DEPENDENCY INJECTION

  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  // COMPONENT STATE

  // Track the registration request status
  readonly isLoading = signal(false);

  // Store feedback messages
  readonly errorMessage = signal('');
  readonly successMessage = signal('');

  // Control password visibility
  readonly showPassword = signal(false);
  readonly showConfirmPassword = signal(false);

  // REGISTRATION FORM

  readonly registerForm = this.fb.nonNullable.group(
    {
      username: ['', [Validators.required, Validators.maxLength(50), Validators.pattern(/\S/)]],

      phoneNumber: ['', [Validators.maxLength(20)]],

      email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],

      password: ['', [Validators.required, Validators.pattern(/\S/)]],

      confirmPassword: ['', [Validators.required]],
    },
    {
      // Validate that both passwords match
      validators: passwordMatchValidator('password', 'confirmPassword'),
    },
  );

  // PASSWORD VISIBILITY

  // Toggle password visibility
  togglePassword(): void {
    this.showPassword.update((value) => !value);
  }

  // Toggle confirmation password visibility
  toggleConfirmPassword(): void {
    this.showConfirmPassword.update((value) => !value);
  }

  // FORM SUBMISSION

  // Submit the registration form
  onSubmit(): void {
    // Prevent multiple simultaneous requests
    if (this.isLoading()) {
      return;
    }

    // Clear previous feedback messages
    this.errorMessage.set('');
    this.successMessage.set('');

    // Stop submission if the form is invalid
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    // Retrieve form values
    const formValues = this.registerForm.getRawValue();

    // Build the registration request
    const request: RegisterRequest = {
      username: formValues.username.trim(),
      email: formValues.email.trim(),
      password: formValues.password,
    };

    // Include the optional phone number only when provided
    if (formValues.phoneNumber.trim()) {
      request.phoneNumber = formValues.phoneNumber.trim();
    }

    // Start the registration request
    this.isLoading.set(true);

    this.authService
      .register(request)
      .pipe(
        // Reset the loading state when the request terminates
        finalize(() => this.isLoading.set(false)),
      )
      .subscribe({
        next: () => {
          // Reset the registration form
          this.registerForm.reset();

          this.showPassword.set(false);
          this.showConfirmPassword.set(false);

          // Redirect to login after successful registration
          this.router.navigate(['/login'], {
            state: {
              registrationSuccess: true,
            },
          });
        },

        error: (error) => {
          // Display the backend error or a fallback message
          this.errorMessage.set(
            error.error?.msg || 'Si è verificato un errore durante la registrazione.',
          );
        },
      });
  }
}
