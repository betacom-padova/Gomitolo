import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cat } from '../models/cat';

@Injectable({
  providedIn: 'root'
})
export class CatService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:9090/rest/cat';
  private adoptionUrl = 'http://localhost:9090/rest/adoption';

  // Recupera solo i gatti adottabili (Customer)
  getAvailableCats(): Observable<Cat[]> {
    return this.http.get<Cat[]>(`${this.apiUrl}/available`);
  }

  // Recupera TUTTI i gatti (Admin)
  getAllCats(): Observable<Cat[]> {
    return this.http.get<Cat[]>(`${this.apiUrl}/list`);
  }

  // --- METODO MANCANTE: Crea un nuovo gatto ---
  createCat(catData: Cat): Observable<Cat> {
    return this.http.post<Cat>(`${this.apiUrl}/create`, catData);
  }

  // Aggiorna un gatto esistente
  updateCat(catData: any): Observable<any> {
    return this.http.patch(`${this.apiUrl}/update`, catData);
  }

  // Invio richiesta di adozione
  submitAdoptionRequest(adoptionData: any): Observable<any> {
    return this.http.post(`${this.adoptionUrl}/create`, adoptionData); 
  }
}
