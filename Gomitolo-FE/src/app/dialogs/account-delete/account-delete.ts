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

import { passwordMatchValidator } from '../../validators/password-match';

@Component({
  selector: 'app-account-delete',
  imports: [ReactiveFormsModule],
  templateUrl: './account-delete.html',
  styleUrl: './account-delete.css',
})
export class AccountDelete {
  // DEPENDENCY INJECTION

  private readonly fb = inject(FormBuilder);

  // DIALOG REFERENCE

  // Retrieve the native HTML dialog element
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('deleteDialog');

  // COMPONENT OUTPUTS

  // Notify the parent component when the dialog is closed
  readonly closed = output<void>();

  // COMPONENT STATE

  // Store feedback messages
  readonly errorMessage = signal('');

  // Control password visibility
  readonly showPassword = signal(false);
  readonly showConfirmPassword = signal(false);

  // ACCOUNT DELETION FORM

  readonly deleteForm = this.fb.nonNullable.group(
    {
      password: ['', [Validators.required, Validators.pattern(/\S/)]],

      confirmPassword: ['', [Validators.required]],
    },
    {
      // Validate that both passwords match
      validators: passwordMatchValidator('password', 'confirmPassword'),
    },
  );

  // COMPONENT INITIALIZATION

  constructor() {
    // Open the dialog after the component has been rendered
    afterNextRender(() => {
      this.dialog().nativeElement.showModal();
    });
  }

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

  // Validate the account deletion request
  onSubmit(): void {
    this.errorMessage.set('');

    // Stop submission if the form is invalid
    if (this.deleteForm.invalid) {
      this.deleteForm.markAllAsTouched();
      return;
    }

    // TODO: Connect the form to the authenticated account deletion endpoint
    this.errorMessage.set("L'eliminazione dell'account non è ancora disponibile.");
  }

  // DIALOG MANAGEMENT

  // Close the native dialog
  closeDialog(): void {
    this.dialog().nativeElement.close();
  }

  // Clear sensitive information and notify the parent component
  onDialogClosed(): void {
    this.deleteForm.reset();

    this.errorMessage.set('');

    this.showPassword.set(false);
    this.showConfirmPassword.set(false);

    this.closed.emit();
  }
}
