import {
  Component,
  ElementRef,
  afterNextRender,
  inject,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';

import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { finalize } from 'rxjs';

import { UserService } from '../../services/user-service';
import { AuthService } from '../../services/auth-service';
import { User } from '../../models/user';
import { UserRole } from '../../models/user-role';
import { UpdateUserRequest } from '../../models/update-user-request';

@Component({
  selector: 'app-user-role-update',
  imports: [ReactiveFormsModule],
  templateUrl: './user-role-update.html',
  styleUrl: './user-role-update.css',
})
export class UserRoleUpdate {
  // DEPENDENCY INJECTION

  private readonly fb = inject(FormBuilder);
  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);

  // COMPONENT INPUTS AND OUTPUTS

  // Receive the selected user from the parent component
  readonly user = input.required<User>();

  // Notify the parent component when the role is updated
  readonly updated = output<void>();

  // Notify the parent component when the dialog is closed
  readonly closed = output<void>();

  // DIALOG REFERENCE

  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('roleDialog');

  // COMPONENT STATE

  readonly isSaving = signal(false);
  readonly errorMessage = signal('');

  // Available user roles
  readonly roles: UserRole[] = ['ADMIN', 'CUSTOMER'];

  // ROLE FORM

  readonly roleForm = this.fb.nonNullable.group({
    role: this.fb.nonNullable.control<UserRole>('CUSTOMER', Validators.required),
  });

  // Administrator promotion confirmation state
  readonly requiresConfirmation = signal(false);
  readonly promotionConfirmed = signal(false);

  // DIALOG INITIALIZATION

  constructor() {
    afterNextRender(() => {
      // Initialize the form with the current user role
      this.roleForm.reset({
        role: this.user().role,
      });

      // Open the native dialog
      this.dialog().nativeElement.showModal();
    });
  }

  // FORM SUBMISSION

  // Update the selected user's role
  onSubmit(): void {
    // Prevent multiple simultaneous requests
    if (this.isSaving()) {
      return;
    }

    // Clear previous error messages
    this.errorMessage.set('');

    // Verify administrator privileges
    if (!this.authService.isAdmin()) {
      this.errorMessage.set('Operazione non autorizzata.');
      return;
    }

    // Prevent administrators from modifying their own role
    if (this.user().idUser === this.authService.currentUser()?.idUser) {
      this.errorMessage.set('Non puoi modificare il tuo ruolo.');

      return;
    }

    // Validate the form
    if (this.roleForm.invalid) {
      this.roleForm.markAllAsTouched();
      return;
    }

    const newRole = this.roleForm.getRawValue().role;

    // Prevent unnecessary update requests
    if (newRole === this.user().role) {
      return;
    }

    // Build the update request
    const request: UpdateUserRequest = {
      idUser: this.user().idUser,
      role: newRole,
    };

    // Require additional confirmation for administrator promotion
    if (this.user().role === 'CUSTOMER' && request.role === 'ADMIN') {
      if (!this.requiresConfirmation()) {
        this.requiresConfirmation.set(true);
        this.promotionConfirmed.set(false);
        return;
      }

      if (!this.promotionConfirmed()) {
        return;
      }
    }
    
    // Start the update request
    this.isSaving.set(true);

    this.userService
      .updateUser(request)
      .pipe(
        // Reset the saving state when the request terminates
        finalize(() => this.isSaving.set(false)),
      )
      .subscribe({
        next: () => {
          // Notify the parent component
          this.updated.emit();

          // Close the dialog after a successful update
          this.dialog().nativeElement.close();
        },

        error: (error) => {
          // Display the backend error or a fallback message
          this.errorMessage.set(
            error.error?.msg || 'Si è verificato un errore durante la modifica del ruolo.',
          );
        },
      });
  }

  // DIALOG MANAGEMENT

  // Close the dialog unless an update is in progress
  closeDialog(): void {
    if (this.isSaving()) {
      return;
    }

    this.dialog().nativeElement.close();
  }

  // Prevent closing the dialog with Escape during an update
  onDialogCancel(event: Event): void {
    if (this.isSaving()) {
      event.preventDefault();
    }
  }

  // Notify the parent component when the dialog closes
  onDialogClosed(): void {
    this.errorMessage.set('');
    this.closed.emit();
  }

  // Update the promotion confirmation state
  setPromotionConfirmed(confirmed: boolean): void {
    this.promotionConfirmed.set(confirmed);
  }

  // Return to the role selection
  cancelConfirmation(): void {
    this.requiresConfirmation.set(false);
    this.promotionConfirmed.set(false);
    this.errorMessage.set('');
  }

  // Confirm the administrator promotion
  confirmPromotion(): void {
    if (!this.promotionConfirmed() || this.isSaving()) {
      return;
    }

    this.onSubmit();
  }
}
