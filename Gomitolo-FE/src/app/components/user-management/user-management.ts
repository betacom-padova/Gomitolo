import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';

import { AuthService } from '../../services/auth-service';
import { UserService } from '../../services/user-service';
import { User } from '../../models/user';
import { UserRoleUpdate } from '../../dialogs/user-role-update/user-role-update';
import { UserDelete } from '../../dialogs/user-delete/user-delete';

@Component({
  selector: 'app-user-management',
  imports: [FormsModule, UserRoleUpdate, UserDelete],
  templateUrl: './user-management.html',
  styleUrl: './user-management.css',
})
export class UserManagement implements OnInit {
  // DEPENDENCY INJECTION

  protected readonly authService = inject(AuthService);
  private readonly userService = inject(UserService);

  // COMPONENT STATE

  // Store the list of registered users
  readonly users = signal<User[]>([]);

  // Store the username search filter
  readonly searchUsername = signal('');

  // Track the loading state
  readonly isLoading = signal(false);

  // Store operation messages
  readonly errorMessage = signal('');
  readonly successMessage = signal('');

  // Store the user selected for the role update
  readonly selectedUser = signal<User | null>(null);

  // Store the user selected for deletion
  readonly userToDelete = signal<User | null>(null);

  // COMPONENT INITIALIZATION

  ngOnInit(): void {
    // Load users only for administrators
    if (this.authService.isAdmin()) {
      this.loadUsers();
    }
  }

  // USER LIST

  // Retrieve all registered users
  loadUsers(): void {
    if (!this.authService.isAdmin() || this.isLoading()) {
      return;
    }

    this.errorMessage.set('');
    this.isLoading.set(true);

    this.userService
      .getAllUsers()
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (users) => {
          // Sort users by ID
          this.users.set([...users].sort((a, b) => a.idUser - b.idUser));
        },

        error: (error) => {
          this.users.set([]);

          this.errorMessage.set(
            error.error?.msg || 'Impossibile recuperare la lista degli utenti.',
          );
        },
      });
  }

  // USER SEARCH

  // Search users by username
  searchUsers(): void {
    if (!this.authService.isAdmin() || this.isLoading()) {
      return;
    }

    this.errorMessage.set('');

    const username = this.searchUsername().trim();

    // Load all users when the search field is empty
    if (!username) {
      this.loadUsers();
      return;
    }

    this.isLoading.set(true);

    this.userService
      .searchByUsername(username)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (users) => {
          this.users.set([...users].sort((a, b) => a.idUser - b.idUser));
        },

        error: (error) => {
          this.users.set([]);

          this.errorMessage.set(
            error.error?.msg || 'Si è verificato un errore durante la ricerca.',
          );
        },
      });
  }

  // Reset the search filter and reload all users
  resetSearch(): void {
    if (this.isLoading()) {
      return;
    }

    this.searchUsername.set('');
    this.successMessage.set('');

    this.loadUsers();
  }

  // ROLE UPDATE DIALOG

  // Open the role update dialog
  openRoleDialog(user: User): void {
    if (!this.authService.isAdmin()) {
      return;
    }

    // Prevent administrators from modifying their own role
    if (user.idUser === this.authService.currentUser()?.idUser) {
      return;
    }

    // Prevent opening multiple dialogs
    if (this.selectedUser() || this.userToDelete()) {
      return;
    }

    this.errorMessage.set('');
    this.successMessage.set('');

    this.selectedUser.set(user);
  }

  // Close the role update dialog
  closeRoleDialog(): void {
    this.selectedUser.set(null);
  }

  // Refresh the list after a successful role update
  onRoleUpdated(): void {
    this.successMessage.set('Ruolo utente aggiornato correttamente.');

    // Preserve the current search filter
    this.searchUsers();
  }

  // USER DELETE DIALOG

  // Open the deletion dialog for the selected user
  openDeleteDialog(user: User): void {
    // Verify administrator privileges
    if (!this.authService.isAdmin()) {
      return;
    }

    // Prevent administrators from deleting their own account
    if (user.idUser === this.authService.currentUser()?.idUser) {
      return;
    }

    // Prevent opening multiple dialogs
    if (this.selectedUser() || this.userToDelete()) {
      return;
    }

    // Clear previous operation messages
    this.errorMessage.set('');
    this.successMessage.set('');

    this.userToDelete.set(user);
  }

  // Close the user deletion dialog
  closeDeleteDialog(): void {
    this.userToDelete.set(null);
  }

  // Refresh the user list after successful deletion
  onUserDeleted(): void {
    this.successMessage.set('Utente eliminato correttamente.');

    // Preserve the current search filter
    this.searchUsers();
  }
}
