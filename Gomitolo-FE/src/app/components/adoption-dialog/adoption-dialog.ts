import { Component, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { CatService } from '../../services/cat-service'; // Verifica che il percorso sia corretto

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

  private readonly fb = inject(FormBuilder);
  private readonly catService = inject(CatService);
  private readonly dialogRef = inject(MatDialogRef<AdoptionDialogComponent>);
  private readonly cdr = inject(ChangeDetectorRef);
  
  public data = inject(MAT_DIALOG_DATA) as { catId: number; userId: number };

  constructor() {
    this.adoptionForm = this.fb.group({
      applicantFirstName: ['', Validators.required],
      applicantLastName: ['', Validators.required],
      applicantEmail: ['', [Validators.required, Validators.email]],
      applicantPhoneNumber: ['', Validators.required],
      message: ['']
    });
  }

  onSubmit(): void {
    if (this.adoptionForm.valid && !this.submitting) {
      this.submitting = true;
      this.errorMessage = '';
      this.cdr.detectChanges(); // Aggiorna la UI per mostrare "Invio in corso..."

      // Struttura della richiesta basata sul DTO del backend (AdoptionReq)
      const adoptionRequest = {
        catID: this.data.catId,
        userID: this.data.userId,
        ...this.adoptionForm.value
      };

      this.catService.submitAdoptionRequest(adoptionRequest).subscribe({
        next: (response) => {
          this.submitting = false;
          this.successMessage = 'Richiesta di adozione inviata con successo!';
          this.cdr.detectChanges();
          
          // Chiude il modale dopo 1.5 secondi
          setTimeout(() => {
            this.dialogRef.close(true);
          }, 1500);
        },
        error: (err) => {
          console.error('Errore durante l\'invio della richiesta:', err);
          this.submitting = false; // Sblocca immediatamente il pulsante in caso di errore
          this.errorMessage = err.error?.msg || 'Errore durante l\'invio della richiesta. Riprova.';
          this.cdr.detectChanges(); // Aggiorna la vista per mostrare l'errore
        }
      });
    }
  }

  onCancel(): void {
    this.dialogRef.close(false);
  }
}
