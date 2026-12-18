import { Component, signal } from '@angular/core';

import { AccountDelete } from '../../../dialogs/account-delete/account-delete';

@Component({
  selector: 'app-profile-delete',
  imports: [AccountDelete],
  templateUrl: './profile-delete.html',
  styleUrl: './profile-delete.css',
})
export class ProfileDelete {
  // COMPONENT STATE

  // Track the visibility of the account deletion dialog
  readonly isDialogOpen = signal(false);

  // DIALOG MANAGEMENT

  // Open the account deletion dialog
  openDialog(): void {
    this.isDialogOpen.set(true);
  }

  // Close the account deletion dialog
  closeDialog(): void {
    this.isDialogOpen.set(false);
  }
}
