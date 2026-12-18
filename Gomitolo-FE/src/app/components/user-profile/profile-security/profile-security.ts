import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { passwordMatchValidator } from '../../../validators/password-match';

@Component({
  selector: 'app-profile-security',
  imports: [ReactiveFormsModule],
  templateUrl: './profile-security.html',
  styleUrl: './profile-security.css',
})
export class ProfileSecurity {
  // DEPENDENCY INJECTION

  private readonly fb = inject(FormBuilder);

  // COMPONENT STATE

  // Store feedback messages
  readonly errorMessage = signal('');

  // Control password visibility
  readonly showCurrentPassword = signal(false);
  readonly showNewPassword = signal(false);
  readonly showConfirmPassword = signal(false);

  // CHANGE PASSWORD FORM

  readonly passwordForm = this.fb.nonNullable.group(
    {
      currentPassword: ['', [Validators.required, Validators.pattern(/\S/)]],

      newPassword: ['', [Validators.required, Validators.pattern(/\S/)]],

      confirmPassword: ['', [Validators.required]],
    },
    {
      // Validate that the new passwords match
      validators: passwordMatchValidator('newPassword', 'confirmPassword'),
    },
  );

  // PASSWORD VISIBILITY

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

  // FORM SUBMISSION

  // Validate the password change form
  onSubmit(): void {
    this.errorMessage.set('');

    // Stop submission if the form is invalid
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    const formValues = this.passwordForm.getRawValue();

    // Prevent the user from reusing the current password
    if (formValues.currentPassword === formValues.newPassword) {
      this.errorMessage.set('La nuova password deve essere diversa da quella attuale.');

      return;
    }

    // TODO: Connect the form to the dedicated password change endpoint
    this.errorMessage.set('La modifica della password non è ancora disponibile.');
  }

  // RESET FORM

  // Clear all password fields and feedback messages
  resetForm(): void {
    this.passwordForm.reset();

    this.errorMessage.set('');

    this.showCurrentPassword.set(false);
    this.showNewPassword.set(false);
    this.showConfirmPassword.set(false);
  }
}
