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

import { finalize } from 'rxjs';

import { UserService } from '../../services/user-service';
import { AuthService } from '../../services/auth-service';
import { User } from '../../models/user';

@Component({
  selector: 'app-user-delete',
  imports: [],
  templateUrl: './user-delete.html',
  styleUrl: './user-delete.css',
})
export class UserDelete {
  // DEPENDENCY INJECTION

  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);

  // COMPONENT INPUTS AND OUTPUTS

  // Receive the selected user from the parent component
  readonly user = input.required<User>();

  // Notify the parent component after successful deletion
  readonly deleted = output<void>();

  // Notify the parent component when the dialog closes
  readonly closed = output<void>();

  // DIALOG REFERENCE

  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('deleteDialog');

  // COMPONENT STATE

  readonly isDeleting = signal(false);
  readonly errorMessage = signal('');

  // DIALOG INITIALIZATION

  constructor() {
    afterNextRender(() => {
      // Open the native dialog
      this.dialog().nativeElement.showModal();
    });
  }

  // USER DELETION

  // Delete the selected user
  onDelete(): void {
    // Prevent multiple simultaneous requests
    if (this.isDeleting()) {
      return;
    }

    this.errorMessage.set('');

    // Verify administrator privileges
    if (!this.authService.isAdmin()) {
      this.errorMessage.set('Operazione non autorizzata.');
      return;
    }

    // Prevent administrators from deleting their own account
    if (this.user().idUser === this.authService.currentUser()?.idUser) {
      this.errorMessage.set('Non puoi eliminare il tuo account da questa pagina.');

      return;
    }

    // Start the deletion request
    this.isDeleting.set(true);

    this.userService
      .deleteUser(this.user().idUser)
      .pipe(
        // Reset the deletion state when the request terminates
        finalize(() => this.isDeleting.set(false)),
      )
      .subscribe({
        next: () => {
          // Notify the parent component
          this.deleted.emit();

          // Close the dialog after successful deletion
          this.dialog().nativeElement.close();
        },

        error: (error) => {
          // Display the backend error or a fallback message
          this.errorMessage.set(
            error.error?.msg || "Si è verificato un errore durante l'eliminazione dell'utente.",
          );
        },
      });
  }

  // DIALOG MANAGEMENT

  // Close the dialog unless a deletion is in progress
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

  // Notify the parent component when the dialog closes
  onDialogClosed(): void {
    this.errorMessage.set('');
    this.closed.emit();
  }
}
