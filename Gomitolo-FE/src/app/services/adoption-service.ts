import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AdoptionService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:9090/rest/adoption';

  getAdoptionsByCat(catId: number): Observable<any[]> {
    const params = new HttpParams().set('idCat', catId.toString());
    return this.http.get<any[]>(`${this.apiUrl}/list`, { params });
  }

  updateAdoptionStatus(payload: any): Observable<any> {
    return this.http.patch<any>(`${this.apiUrl}/update`, payload);
  }

  // Ripristinato il suffisso /create per corrispondere al @PostMapping("/create") del controller Java
  createAdoption(payload: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/create`, payload);
  }
}
