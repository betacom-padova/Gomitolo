import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';

import { AuthService } from '../../../services/auth-service';
import { UserService } from '../../../services/user-service';
import { ChangePasswordRequest } from '../../../models/change-password-request';
import { passwordMatchValidator } from '../../../validators/password-match';

@Component({
  selector: 'app-profile-security',
  imports: [ReactiveFormsModule],
  templateUrl: './profile-security.html',
  styleUrl: './profile-security.css',
})
export class ProfileSecurity {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly userService = inject(UserService);

  // Request state
  readonly isSaving = signal(false);

  // Feedback messages
  readonly errorMessage = signal('');
  readonly successMessage = signal('');

  // Password visibility
  readonly showCurrentPassword = signal(false);
  readonly showNewPassword = signal(false);
  readonly showConfirmPassword = signal(false);

  // Password change form
  readonly passwordForm = this.fb.nonNullable.group(
    {
      currentPassword: ['', [Validators.required, Validators.pattern(/\S/)]],

      newPassword: ['', [Validators.required, Validators.pattern(/\S/)]],

      confirmPassword: ['', [Validators.required]],
    },
    {
      validators: passwordMatchValidator('newPassword', 'confirmPassword'),
    },
  );

  // Toggle current password visibility
  toggleCurrentPassword(): void {
    this.showCurrentPassword.update((value) => !value);
  }

  // Toggle new password visibility
  toggleNewPassword(): void {
    this.showNewPassword.update((value) => !value);
  }

  // Toggle confirmation password visibility
  toggleConfirmPassword(): void {
    this.showConfirmPassword.update((value) => !value);
  }

  // Submit the password change request
  onSubmit(): void {
    // Prevent multiple requests
    if (this.isSaving()) {
      return;
    }

    this.errorMessage.set('');
    this.successMessage.set('');

    // Validate the form
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    // Retrieve the currently logged-in user
    const currentUser = this.authService.currentUser();

    if (!currentUser) {
      this.errorMessage.set('Utente non autenticato.');
      return;
    }

    const formValues = this.passwordForm.getRawValue();

    // Prevent reuse of the current password
    if (formValues.currentPassword === formValues.newPassword) {
      this.errorMessage.set('La nuova password deve essere diversa da quella attuale.');
      return;
    }

    // Build the request
    const request: ChangePasswordRequest = {
      idUser: currentUser.idUser,
      currentPassword: formValues.currentPassword,
      newPassword: formValues.newPassword,
    };

    this.isSaving.set(true);

    // Send the request to the backend
    this.userService
      .changePassword(request)
      .pipe(finalize(() => this.isSaving.set(false)))
      .subscribe({
        next: () => {
          // Clear sensitive form data
          this.passwordForm.reset();

          // Restore password visibility settings
          this.showCurrentPassword.set(false);
          this.showNewPassword.set(false);
          this.showConfirmPassword.set(false);

          this.successMessage.set('Password aggiornata correttamente.');
        },

        error: (error) => {
          // Display the backend error message
          this.errorMessage.set(
            error.error?.msg || 'Si è verificato un errore durante la modifica della password.',
          );
        },
      });
  }

  // Reset the form
  resetForm(): void {
    if (this.isSaving()) {
      return;
    }

    this.passwordForm.reset();

    this.errorMessage.set('');
    this.successMessage.set('');

    this.showCurrentPassword.set(false);
    this.showNewPassword.set(false);
    this.showConfirmPassword.set(false);
  }
}
