import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';

import { AuthService } from '../../../services/auth-service';
import { UserService } from '../../../services/user-service';
import { User } from '../../../models/user';
import { UpdateUserRequest } from '../../../models/update-user-request';

@Component({
  selector: 'app-profile-details',
  imports: [ReactiveFormsModule],
  templateUrl: './profile-details.html',
  styleUrl: './profile-details.css',
})
export class ProfileDetails implements OnInit {
  // DEPENDENCY INJECTION

  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly userService = inject(UserService);

  // COMPONENT STATE

  // Store the original user information
  readonly originalUser = signal<User | null>(null);

  // Track loading and saving operations
  readonly isLoading = signal(false);
  readonly isSaving = signal(false);

  // Store feedback messages
  readonly errorMessage = signal('');
  readonly successMessage = signal('');

  // PROFILE FORM

  readonly profileForm = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.maxLength(50), Validators.pattern(/\S/)]],

    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],

    phoneNumber: ['', [Validators.maxLength(20)]],
  });

  // COMPONENT INITIALIZATION

  ngOnInit(): void {
    this.loadUser();
  }

  // LOAD USER INFORMATION

  // Retrieve the authenticated user's information
  loadUser(): void {
    this.errorMessage.set('');

    const currentUser = this.authService.currentUser();

    if (!currentUser) {
      this.errorMessage.set('Utente non autenticato.');
      return;
    }

    this.isLoading.set(true);

    this.userService
      .getByUsername(currentUser.username)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (user) => {
          // Store the original user information
          this.originalUser.set(user);

          // Populate the form with the retrieved information
          this.profileForm.reset({
            username: user.username,
            email: user.email,
            phoneNumber: user.phoneNumber ?? '',
          });
        },

        error: (error) => {
          this.errorMessage.set(error.error?.msg || 'Impossibile recuperare i dati del profilo.');
        },
      });
  }

  // UPDATE USER INFORMATION

  // Submit the modified profile information
  onSubmit(): void {
    if (this.isSaving() || this.isLoading()) {
      return;
    }

    this.errorMessage.set('');
    this.successMessage.set('');

    // Validate the profile form
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }

    const originalUser = this.originalUser();

    if (!originalUser) {
      this.errorMessage.set('Dati utente non disponibili.');
      return;
    }

    const formValues = this.profileForm.getRawValue();

    // Normalize the form values
    const username = formValues.username.trim();
    const email = formValues.email.trim();
    const phoneNumber = formValues.phoneNumber.trim();

    // Initialize the update request
    const request: UpdateUserRequest = {
      idUser: originalUser.idUser,
    };

    // Include only modified fields
    if (username !== originalUser.username) {
      request.username = username;
    }

    if (email !== originalUser.email) {
      request.email = email;
    }

    if (phoneNumber !== (originalUser.phoneNumber ?? '')) {
      // Phone number removal is not supported by the current backend
      if (!phoneNumber) {
        this.errorMessage.set('Al momento non è possibile rimuovere il numero di telefono.');

        return;
      }

      request.phoneNumber = phoneNumber;
    }

    // Stop submission if no fields have changed
    if (Object.keys(request).length === 1) {
      this.successMessage.set('Non ci sono modifiche da salvare.');
      return;
    }

    this.isSaving.set(true);

    this.userService
      .updateUser(request)
      .pipe(finalize(() => this.isSaving.set(false)))
      .subscribe({
        next: () => {
          // Update the username in the authentication state
          if (request.username !== undefined) {
            this.authService.updateUsername(request.username);
          }

          // Display a success message
          this.successMessage.set('Profilo aggiornato correttamente.');

          // Reload the updated information from the backend
          this.loadUser();
        },

        error: (error) => {
          this.errorMessage.set(
            error.error?.msg || "Si è verificato un errore durante l'aggiornamento.",
          );
        },
      });
  }

  // RESET FORM

  // Restore the original user information
  resetForm(): void {
    const user = this.originalUser();

    if (!user || this.isSaving() || this.isLoading()) {
      return;
    }

    this.profileForm.reset({
      username: user.username,
      email: user.email,
      phoneNumber: user.phoneNumber ?? '',
    });

    this.errorMessage.set('');
    this.successMessage.set('');
  }
}
