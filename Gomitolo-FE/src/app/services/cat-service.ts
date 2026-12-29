import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Cat } from '../models/cat';

@Injectable({
  providedIn: 'root'
})
export class CatService {
  private apiUrl = 'http://localhost:9090/rest/cat';
  private adoptionUrl = 'http://localhost:9090/rest/adoption';

  constructor(private http: HttpClient) {}

  // Customer: Recupera solo i gatti adottabili
  getAvailableCats(): Observable<Cat[]> {
    return this.http.get<Cat[]>(`${this.apiUrl}/available`);
  }

  // Admin: Recupera TUTTI i gatti (usando l'endpoint /list senza parametri)
  getAllCats(): Observable<Cat[]> {
    return this.http.get<Cat[]>(`${this.apiUrl}/list`);
  }

  // Admin: Aggiorna lo stato o i dati del gatto usando /update esistente
  updateCat(catData: any): Observable<any> {
    return this.http.patch(`${this.apiUrl}/update`, catData);
  }

  // Invio richiesta di adozione
  submitAdoptionRequest(adoptionData: any): Observable<any> {
    return this.http.post(`${this.adoptionUrl}/create`, adoptionData); 
  }
}
