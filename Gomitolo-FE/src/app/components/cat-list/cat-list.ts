import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatDialog } from '@angular/material/dialog';
import { CatService } from '../../services/cat';
import { AuthService } from '../../services/auth-service';
import { Cat } from '../../models/cat';
import { AdoptionDialogComponent } from '../adoption-dialog/adoption-dialog';

@Component({
  selector: 'app-cat-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './cat-list.html',
  styleUrls: ['./cat-list.css']
})
export class CatListComponent implements OnInit {
  
  cats: Cat[] = [];
  loading: boolean = true;
  errorMessage: string = '';
  isAdmin: boolean = false; 

  // Iniezione delle dipendenze con inject()
  private readonly catService = inject(CatService);
  private readonly authService = inject(AuthService);
  private readonly dialog = inject(MatDialog);
  private readonly cdr = inject(ChangeDetectorRef);

  ngOnInit(): void {
    this.loadCats();
  }

  loadCats(): void {
    this.loading = true;
    this.errorMessage = '';

    const request$ = this.isAdmin 
      ? this.catService.getAllCats() 
      : this.catService.getAvailableCats();

    request$.subscribe({
      next: (data) => {
        this.cats = data;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Errore nel caricamento della lista dei gatti:', err);
        this.errorMessage = 'Impossibile caricare la lista dei gatti. Riprova più tardi.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  openAdoptionDialog(cat: Cat): void {
    // 1. Verifica se l'utente è loggato usando il Signal isLogged() dell'AuthService
    if (!this.authService.isLogged()) {
      alert('Devi effettuare il login per poter inviare una richiesta di adozione!');
      return;
    }

    // 2. Recupera l'ID dell'utente loggato usando la proprietà idUser definita in LoginResponse
    const user = this.authService.currentUser();
    const currentUserId = user?.idUser;

    if (!currentUserId) {
      alert('Errore: Impossibile recuperare l\'ID dell\'utente loggato.');
      return;
    }

    // 3. Apre il modale passando catID e userID corretti al backend
    const dialogRef = this.dialog.open(AdoptionDialogComponent, {
      width: '500px',
      data: { 
        catId: cat.idCat,
        userId: currentUserId 
      }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.loadCats(); // Ricarica la lista dopo il successo dell'adozione
      }
    });
  }
}
