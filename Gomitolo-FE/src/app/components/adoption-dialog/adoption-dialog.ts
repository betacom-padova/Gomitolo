import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { AdoptionService } from '../../services/adoption-service';
import { AuthService } from '../../services/auth-service';

@Component({
  selector: 'app-adoption-dialog',
  standalone: true,
  imports: [
    CommonModule, 
    ReactiveFormsModule, 
    MatDialogModule, 
    MatFormFieldModule, 
    MatInputModule
  ],
  templateUrl: './adoption-dialog.html',
  styleUrls: ['./adoption-dialog.css']
})
export class AdoptionDialogComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly adoptionService = inject(AdoptionService);
  private readonly authService = inject(AuthService);
  private readonly dialogRef = inject(MatDialogRef<AdoptionDialogComponent>);
  private readonly data = inject(MAT_DIALOG_DATA);

  adoptionForm!: FormGroup;
  submitting: boolean = false;
  successMessage: string = '';
  errorMessage: string = '';

  ngOnInit(): void {
    this.adoptionForm = this.fb.group({
      applicantFirstName: [''],
      applicantLastName: [''],
      applicantEmail: [''],
      applicantPhoneNumber: [''],
      message: ['']
    });
  }

  onSubmit(): void {
    this.submitting = true;
    this.errorMessage = '';

    const currentUser = this.authService.currentUser();

    // Mappa i campi attesi dal backend (catID, userID, username)
    const payload = {
      catID: this.data.catId || this.data.catID,
      userID: this.data.userId || this.data.idUser,
      username: currentUser?.username,
      ...this.adoptionForm.value
    };

    this.adoptionService.createAdoption(payload).subscribe({
      next: () => {
        this.submitting = false;
        this.successMessage = 'Richiesta inviata con successo!';
        setTimeout(() => this.dialogRef.close(true), 2000);
      },
      error: (err: any) => {
        console.error('Errore invio richiesta:', err);
        this.submitting = false;
        this.errorMessage = err?.error?.msg || 'Errore durante l\'invio della richiesta. Riprova.';
      }
    });
  }

  onCancel(): void {
    this.dialogRef.close(false);
  }
}
