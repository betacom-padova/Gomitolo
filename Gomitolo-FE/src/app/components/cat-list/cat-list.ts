import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialog } from '@angular/material/dialog';
import { finalize } from 'rxjs';
import { CatService } from '../../services/cat-service';
import { AuthService } from '../../services/auth-service';
import { AdoptionService } from '../../services/adoption-service';
import { Cat } from '../../models/cat';
import { AdoptionDialogComponent } from '../adoption-dialog/adoption-dialog';

@Component({
  selector: 'app-cat-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './cat-list.html',
  styleUrls: ['./cat-list.css']
})
export class CatListComponent implements OnInit {
  
  // --- PROPRIETÀ PRINCIPALI ---
  cats: Cat[] = [];
  loading: boolean = true;
  errorMessage: string = '';
  isAdmin: boolean = false; 

  // --- PROPRIETÀ PER I FILTRI ADMIN ---
  selectedStatusFilter: string = 'ALL';          // Filtro per stato richiesta
  selectedAdoptionStatusFilter: string = 'ALL';  // Filtro per stato micio (Disponibile / Adottato)
  searchCatName: string = '';                    // Testo di ricerca per nome gatto
  catAdoptions: { [catId: number]: any[] } = {}; // Mappa delle richieste di adozione per ID gatto

  // --- STATI PER IL FORM IN-PAGE (CREAZIONE / MODIFICA GATTO) ---
  showCatForm: boolean = false;
  isEditing: boolean = false;
  editingCatId: number | null = null;
  catForm!: FormGroup;
  imagePreviewError: boolean = false;
  submittingCat: boolean = false;

  // --- INEZIONE DELLE DIPENDENZE (Angular 14+ inject style) ---
  private readonly catService = inject(CatService);
  private readonly authService = inject(AuthService);
  private readonly adoptionService = inject(AdoptionService);
  private readonly dialog = inject(MatDialog);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly fb = inject(FormBuilder);

  ngOnInit(): void {
    // Verifica se l'utente connesso possiene i privilegi di Amministratore
    this.isAdmin = this.authService.isAdmin();
    this.initCatForm();
    this.loadCats();
  }

  /**
   * Inizializza o resetta il form reattivo per la creazione/modifica del gatto.
   * Se viene passato un oggetto Cat, popola i campi per la modifica.
   */
  initCatForm(cat?: Cat): void {
    this.catForm = this.fb.group({
      name: [cat ? cat.name : '', [Validators.required, Validators.minLength(2)]],
      birthYear: [cat ? cat.birthYear : '', Validators.required],
      gender: [cat ? cat.gender : true, Validators.required],
      shelterEntryYear: [cat ? cat.shelterEntryYear : new Date().getFullYear(), [Validators.required, Validators.min(2000)]],
      sterilized: [cat ? cat.sterilized : false, Validators.required],
      imageUrl: [cat ? cat.imageUrl : '', [Validators.required]],
      description: [cat ? cat.description : '', [Validators.required, Validators.minLength(10)]],
      adopted: [cat ? cat.adopted : false]
    });
    this.imagePreviewError = false;
  }

  /**
   * Apre il form in-page pulito per la creazione di un nuovo gatto.
   */
  openCreateCatForm(): void {
    this.isEditing = false;
    this.editingCatId = null;
    this.initCatForm();
    this.showCatForm = true;
  }

  /**
   * Apre il form in-page pre-compilato con i dati del gatto selezionato per la modifica.
   */
  openEditCatForm(cat: Cat): void {
    this.isEditing = true;
    this.editingCatId = cat.idCat || null;
    this.initCatForm(cat);
    this.showCatForm = true;
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  /**
   * Chiude il form di creazione/modifica e resetta i campi.
   */
  cancelCatForm(): void {
    this.showCatForm = false;
    this.isEditing = false;
    this.editingCatId = null;
    this.catForm.reset();
  }

  /**
   * Gestisce l'errore di caricamento dell'immagine nell'anteprima live.
   */
  onImageError(): void {
    this.imagePreviewError = true;
  }

  /**
   * Conferma il corretto caricamento dell'immagine nell'anteprima live.
   */
  onImageLoad(): void {
    this.imagePreviewError = false;
  }

  /**
   * Gestisce il salvataggio dei dati (smista automaticamente tra creazione e aggiornamento).
   * Utilizza `finalize` per garantire lo sblocco del pulsante di invio in ogni circostanza.
   */
  saveCat(): void {
    if (this.catForm.invalid) {
      this.catForm.markAllAsTouched();
      return;
    }

    this.submittingCat = true;
    const formValues = this.catForm.value;

    // Se siamo in modalità modifica, aggiunge l'ID del gatto al payload
    const request$ = this.isEditing && this.editingCatId
      ? this.catService.updateCat({ ...formValues, idCat: this.editingCatId })
      : this.catService.createCat(formValues);

    request$.pipe(
      finalize(() => {
        // Eseguito sempre alla conclusione della chiamata (successo o errore)
        this.submittingCat = false;
        this.cdr.detectChanges();
      })
    ).subscribe({
      next: () => {
        console.log('Operazione completata con successo');
        this.showCatForm = false;
        this.loadCats();
      },
      error: (err) => {
        console.error('Errore durante il salvataggio del gatto:', err);
        
        // Controllo di fallback nel caso in cui il server risponda con 200/201 ma senza JSON valido
        if (err.status === 200 || err.status === 201) {
          this.showCatForm = false;
          this.loadCats();
        } else {
          alert('Impossibile salvare il gatto. Controlla la console per i dettagli.');
        }
      }
    });
  }

  /**
   * Getter per filtrare i gatti in base alla ricerca testuale e allo stato di adozione.
   */
  get filteredCats(): Cat[] {
    let result = this.cats;

    if (this.searchCatName.trim()) {
      const query = this.searchCatName.toLowerCase();
      result = result.filter(cat => cat.name.toLowerCase().includes(query));
    }

    if (this.selectedAdoptionStatusFilter === 'AVAILABLE') {
      result = result.filter(cat => !cat.adopted);
    } else if (this.selectedAdoptionStatusFilter === 'ADOPTED') {
      result = result.filter(cat => cat.adopted);
    }

    return result;
  }

  /**
   * Filtra le richieste di adozione per un determinato gatto in base allo stato selezionato.
   */
  getFilteredRequests(catId: number): any[] {
    const requests = this.catAdoptions[catId] || [];
    if (this.selectedStatusFilter === 'ALL') {
      return requests;
    }
    return requests.filter(req => (req.requestStatus || req.status) === this.selectedStatusFilter);
  }

  /**
   * Carica la lista dei gatti (tutti se admin, solo disponibili se customer).
   */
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

        // Se l'utente è admin, carica anche le richieste di adozione per ogni gatto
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

  /**
   * Recupera dal server le richieste di adozione associate a uno specifico gatto.
   */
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

  /**
   * Gestisce l'aggiornamento dello stato di una richiesta di adozione (Admin).
   */
  updateAdoptionStatus(catId: number, req: any, event: any): void {
    const newStatus = event.target.value;
    const resolvedAdoptionId = req.adoptionID || req.idAdoption || req.adoptionId || req.id;

    if (!resolvedAdoptionId) {
      alert('Errore critico: ID della richiesta non trovato.');
      return;
    }

    const updatePayload = {
      ...req,
      adoptionID: resolvedAdoptionId,
      requestStatus: newStatus
    };

    this.adoptionService.updateAdoptionStatus(updatePayload).subscribe({
      next: () => {
        this.loadRequestsForCat(catId);
      },
      error: (err) => {
        console.error('Errore aggiornamento stato richiesta:', err);
        alert('Impossibile aggiornare lo stato della richiesta.');
      }
    });
  }

  /**
   * Inverte lo stato di adozione del gatto (Disponibile / Adottato) per l'Admin.
   */
  toggleAdoptedStatus(cat: Cat): void {
    if (!this.isAdmin) return;

    const newAdoptedState = !cat.adopted;
    const updatePayload = { ...cat, adopted: newAdoptedState };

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

  /**
   * Apre il dialogo modale per consentire al cliente di inviare una richiesta di adozione.
   */
  openAdoptionDialog(cat: Cat): void {
    if (!this.authService.isLogged()) {
      alert('Devi effettuare il login per poter inviare una richiesta di adozione!');
      return;
    }

    const user = this.authService.currentUser();
    const currentUserId = user?.idUser;

    if (!currentUserId || !cat.idCat) {
      alert('Errore: Dati utente o gatto non validi.');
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
  /* formatta gg/mm/aa*/
  formatDate(dateString: string): string {
  if (!dateString) return '';
  const date = new Date(dateString);
  if (isNaN(date.getTime())) return dateString; // Restituisce il valore originale se non è una data valida
  
  const day = String(date.getDate()).padStart(2, '0');
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const year = date.getFullYear();
  
  return `${day}/${month}/${year}`;
}

}
