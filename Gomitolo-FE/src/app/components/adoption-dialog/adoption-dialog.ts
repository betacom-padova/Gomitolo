import { Component, Inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { CatService } from '../../services/cat';

@Component({
  selector: 'app-adoption-dialog',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatDialogModule,
    MatInputModule,
    MatFormFieldModule
  ],
  templateUrl: './adoption-dialog.html',
  styleUrls: ['./adoption-dialog.css']
})
export class AdoptionDialogComponent {
  adoptionForm: FormGroup;
  submitting = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private fb: FormBuilder,
    private catService: CatService,
    private dialogRef: MatDialogRef<AdoptionDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { catId: number; userId: number }
  ) {
    this.adoptionForm = this.fb.group({
      applicantFirstName: ['', Validators.required],
      applicantLastName: ['', Validators.required],
      applicantEmail: ['', [Validators.required, Validators.email]],
      applicantPhoneNumber: ['', Validators.required],
      message: ['']
    });
  }

  onSubmit(): void {
    if (this.adoptionForm.valid) {
      this.submitting = true;
      this.errorMessage = '';

      // Mappatura esatta con i campi richiesti dal backend (catID e userID)
      const adoptionRequest = {
        catID: this.data.catId,
        userID: this.data.userId,
        ...this.adoptionForm.value
      };

      this.catService.submitAdoptionRequest(adoptionRequest).subscribe({
        next: (response) => {
          this.submitting = false;
          this.successMessage = 'Richiesta inviata con successo!';
          setTimeout(() => this.dialogRef.close(true), 2000);
        },
        error: (err) => {
          this.submitting = false;
          this.errorMessage = err.error?.message || 'Errore durante l\'invio della richiesta.';
        }
      });
    }
  }

  onCancel(): void {
    this.dialogRef.close(false);
  }
}
