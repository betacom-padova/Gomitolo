import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AdoptionReq } from '../models/adoption';

@Injectable({
  providedIn: 'root'
})
export class AdoptionService {
  private apiUrl = 'http://localhost:9090/rest/adoption';

  constructor(private http: HttpClient) {}

  createAdoption(adoption: AdoptionReq): Observable<any> {
    return this.http.post(`${this.apiUrl}/create`, adoption);
  }
}
