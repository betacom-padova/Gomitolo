import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms'; // Necessario per ngModel nei filtri
import { MatDialog } from '@angular/material/dialog';
import { CatService } from '../../services/cat-service';
import { AuthService } from '../../services/auth-service';
import { AdoptionService } from '../../services/adoption-service';
import { Cat } from '../../models/cat';
import { AdoptionDialogComponent } from '../adoption-dialog/adoption-dialog';

@Component({
  selector: 'app-cat-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './cat-list.html',
  styleUrls: ['./cat-list.css']
})
export class CatListComponent implements OnInit {
  
  cats: Cat[] = [];
  loading: boolean = true;
  errorMessage: string = '';
  isAdmin: boolean = false; 

  // Proprietà per la gestione dei filtri admin
  selectedStatusFilter: string = 'ALL';          // Filtro stato richiesta ('ALL', 'SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED')
  selectedAdoptionStatusFilter: string = 'ALL';  // Filtro stato micio ('ALL', 'AVAILABLE', 'ADOPTED')
  searchCatName: string = '';                    // Testo inserito nella barra di ricerca del gatto

  // Mappa per memorizzare le richieste di adozione per ciascun gatto (idCat)
  catAdoptions: { [catId: number]: any[] } = {};

  private readonly catService = inject(CatService);
  private readonly authService = inject(AuthService);
  private readonly adoptionService = inject(AdoptionService);
  private readonly dialog = inject(MatDialog);
  private readonly cdr = inject(ChangeDetectorRef);

  ngOnInit(): void {
    // Verifica se l'utente loggato è Admin
    this.isAdmin = this.authService.isAdmin();
    this.loadCats();
  }

  // Getter per filtrare i gatti in base alla ricerca testuale e allo stato di adozione
  get filteredCats(): Cat[] {
    let result = this.cats;

    // 1. Filtro per nome del gatto
    if (this.searchCatName.trim()) {
      const query = this.searchCatName.toLowerCase();
      result = result.filter(cat => cat.name.toLowerCase().includes(query));
    }

    // 2. Filtro per stato di adozione (Disponibile / Adottato)
    if (this.selectedAdoptionStatusFilter === 'AVAILABLE') {
      result = result.filter(cat => !cat.adopted);
    } else if (this.selectedAdoptionStatusFilter === 'ADOPTED') {
      result = result.filter(cat => cat.adopted);
    }

    return result;
  }

  // Getter per filtrare le richieste di un gatto in base allo stato selezionato
  getFilteredRequests(catId: number): any[] {
    const requests = this.catAdoptions[catId] || [];
    if (this.selectedStatusFilter === 'ALL') {
      return requests;
    }
    return requests.filter(req => (req.requestStatus || req.status) === this.selectedStatusFilter);
  }

  loadCats(): void {
    this.loading = true;
    this.errorMessage = '';

    // Se admin carica TUTTI i gatti, altrimenti solo quelli disponibili
    const request$ = this.isAdmin 
      ? this.catService.getAllCats() 
      : this.catService.getAvailableCats();

    request$.subscribe({
      next: (data) => {
        this.cats = data;
        this.loading = false;

        // Se è admin, recupera le richieste di adozione per ciascun gatto
        if (this.isAdmin) {
          this.cats.forEach(cat => {
            if (cat.idCat) {
              this.loadRequestsForCat(cat.idCat);
            }
          });
        }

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

  loadRequestsForCat(catId: number): void {
    this.adoptionService.getAdoptionsByCat(catId).subscribe({
      next: (requests) => {
        this.catAdoptions[catId] = requests;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error(`Errore nel caricamento adozioni per il gatto ${catId}`, err);
      }
    });
  }

  // Metodo per gestire l'aggiornamento dello stato della richiesta tramite il menu a tendina
  updateAdoptionStatus(catId: number, req: any, event: any): void {
    const newStatus = event.target.value;

    // Cerchiamo l'ID tra tutte le varianti possibili
    const resolvedAdoptionId = req.adoptionID || req.idAdoption || req.adoptionId || req.id || req.id_adoption;

    if (!resolvedAdoptionId) {
      console.error('ATTENZIONE: Nessun ID trovato nell\'oggetto richiesta!');
      alert('Errore critico: L\'oggetto della richiesta non contiene un ID valido.');
      return;
    }

    const updatePayload = {
      ...req,
      adoptionID: resolvedAdoptionId,
      requestStatus: newStatus
    };

    this.adoptionService.updateAdoptionStatus(updatePayload).subscribe({
      next: () => {
        console.log('Stato richiesta aggiornato con successo');
        this.loadRequestsForCat(catId);
      },
      error: (err) => {
        console.error('Errore dettagliato dal server:', err);
        alert('Impossibile aggiornare lo stato della richiesta.');
      }
    });
  }

  // Metodo per l'Admin per cambiare lo stato di adozione del gatto
  toggleAdoptedStatus(cat: Cat): void {
    if (!this.isAdmin) return;

    const newAdoptedState = !cat.adopted;

    const updatePayload = {
      idCat: cat.idCat,
      name: cat.name,
      birthYear: cat.birthYear,
      gender: cat.gender,
      shelterEntryYear: cat.shelterEntryYear,
      sterilized: cat.sterilized,
      imageUrl: cat.imageUrl,
      description: cat.description,
      adopted: newAdoptedState
    };

    this.catService.updateCat(updatePayload).subscribe({
      next: () => {
        cat.adopted = newAdoptedState;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Errore durante l\'aggiornamento dello stato:', err);
        alert('Impossibile aggiornare lo stato di adozione.');
      }
    });
  }

  openAdoptionDialog(cat: Cat): void {
    if (!this.authService.isLogged()) {
      alert('Devi effettuare il login per poter inviare una richiesta di adozione!');
      return;
    }

    const user = this.authService.currentUser();
    const currentUserId = user?.idUser;

    if (!currentUserId) {
      alert('Errore: Impossibile recuperare l\'ID dell\'utente loggato.');
      return;
    }

    if (!cat.idCat) {
      alert('Errore: ID del gatto non valido.');
      return;
    }

    const dialogRef = this.dialog.open(AdoptionDialogComponent, {
      width: '500px',
      data: { 
        catId: cat.idCat,
        userId: currentUserId 
      }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.loadCats();
      }
    });
  }
}
