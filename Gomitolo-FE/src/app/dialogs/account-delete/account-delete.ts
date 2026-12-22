import {
  Component,
  ElementRef,
  afterNextRender,
  inject,
  output,
  signal,
  viewChild,
} from '@angular/core';

import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { Router } from '@angular/router';
import { finalize } from 'rxjs';

import { AuthService } from '../../services/auth-service';
import { UserService } from '../../services/user-service';
import { DeleteAccountRequest } from '../../models/delete-account-request';
import { passwordMatchValidator } from '../../validators/password-match';

@Component({
  selector: 'app-account-delete',
  imports: [ReactiveFormsModule],
  templateUrl: './account-delete.html',
  styleUrl: './account-delete.css',
})
export class AccountDelete {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly userService = inject(UserService);
  private readonly router = inject(Router);

  // Reference to the native dialog
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('deleteDialog');

  // Notify the parent component when the dialog closes
  readonly closed = output<void>();

  // Request state
  readonly isDeleting = signal(false);

  // Feedback message
  readonly errorMessage = signal('');

  // Password visibility
  readonly showPassword = signal(false);
  readonly showConfirmPassword = signal(false);

  // Account deletion form
  readonly deleteForm = this.fb.nonNullable.group(
    {
      password: ['', [Validators.required, Validators.pattern(/\S/)]],

      confirmPassword: ['', [Validators.required]],
    },
    {
      validators: passwordMatchValidator('password', 'confirmPassword'),
    },
  );

  constructor() {
    // Open the dialog after rendering
    afterNextRender(() => {
      this.dialog().nativeElement.showModal();
    });
  }

  // Toggle password visibility
  togglePassword(): void {
    this.showPassword.update((value) => !value);
  }

  // Toggle confirmation password visibility
  toggleConfirmPassword(): void {
    this.showConfirmPassword.update((value) => !value);
  }

  // Submit the account deletion request
  onSubmit(): void {
    // Prevent multiple requests
    if (this.isDeleting()) {
      return;
    }

    this.errorMessage.set('');

    // Validate the form
    if (this.deleteForm.invalid) {
      this.deleteForm.markAllAsTouched();
      return;
    }

    // Retrieve the currently logged-in user
    const currentUser = this.authService.currentUser();

    if (!currentUser) {
      this.errorMessage.set('Utente non autenticato.');
      return;
    }

    const formValues = this.deleteForm.getRawValue();

    // Build the deletion request
    const request: DeleteAccountRequest = {
      idUser: currentUser.idUser,
      password: formValues.password,
    };

    this.isDeleting.set(true);

    // Send the request to the backend
    this.userService
      .deleteAccount(request)
      .pipe(finalize(() => this.isDeleting.set(false)))
      .subscribe({
        next: () => {
          // Clear sensitive form data
          this.deleteForm.reset();

          // Close the dialog
          this.dialog().nativeElement.close();

          // Clear the authentication state
          this.authService.logout();

          // Redirect the user to the home page
          this.router.navigate(['/']);
        },

        error: (error) => {
          // Display the backend error message
          this.errorMessage.set(
            error.error?.msg || "Si è verificato un errore durante l'eliminazione dell'account.",
          );
        },
      });
  }

  // Close the dialog
  closeDialog(): void {
    if (this.isDeleting()) {
      return;
    }

    this.dialog().nativeElement.close();
  }

  // Prevent closing the dialog with Escape during deletion
  onDialogCancel(event: Event): void {
    if (this.isDeleting()) {
      event.preventDefault();
    }
  }

  // Reset the dialog state when closed
  onDialogClosed(): void {
    this.deleteForm.reset();
    this.errorMessage.set('');

    this.showPassword.set(false);
    this.showConfirmPassword.set(false);

    this.closed.emit();
  }
}
