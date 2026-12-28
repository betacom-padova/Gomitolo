import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cat } from '../models/cat';

@Injectable({
  providedIn: 'root'
})
export class CatService {
  private apiUrl = 'http://localhost:9090/rest/cat';
  // URL base per le richieste di adozione (gestite da AdoptionController nel backend)
  private adoptionUrl = 'http://localhost:9090/rest/adoption'; // <-- Cambia qui se il prefisso del controller è diverso (es. /rest/adoptions)

  constructor(private http: HttpClient) {}

  // Customer: Recupera solo i gatti adottabili
  getAvailableCats(): Observable<Cat[]> {
    return this.http.get<Cat[]>(`${this.apiUrl}/available`);
  }

  // Admin: Recupera TUTTI i gatti
  getAllCats(): Observable<Cat[]> {
    return this.http.get<Cat[]>(this.apiUrl);
  }

  // Admin: Aggiorna lo stato di adozione
  updateAdoptionStatus(catId: number, adopted: boolean): Observable<Cat> {
    return this.http.patch<Cat>(`${this.apiUrl}/${catId}/status`, { adopted });
  }

  // Invio richiesta di adozione corretto verso il controller dedicato
  submitAdoptionRequest(adoptionData: any): Observable<any> {
    return this.http.post(this.adoptionUrl, adoptionData); 
  }
}
