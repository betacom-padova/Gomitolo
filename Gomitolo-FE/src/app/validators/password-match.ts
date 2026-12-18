import {
  AbstractControl,
  ValidationErrors,
  ValidatorFn
} from '@angular/forms';

// Validate that two password fields contain the same value
export function passwordMatchValidator(
  passwordField: string,
  confirmPasswordField: string
): ValidatorFn {

  return (control: AbstractControl): ValidationErrors | null => {

    // Retrieve both password controls from the form
    const password = control.get(passwordField);
    const confirmPassword = control.get(confirmPasswordField);

    // Skip validation if either control does not exist
    if (!password || !confirmPassword) {
      return null;
    }

    // Return a validation error if the passwords do not match
    if (password.value !== confirmPassword.value) {
      return { passwordMismatch: true };
    }

    // Return null when validation is successful
    return null;

  };

}