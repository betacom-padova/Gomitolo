import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Orders, OrdersReq } from '../models/orders.model';

@Injectable({
  providedIn: 'root'
})
export class OrdersService {

  private http = inject(HttpClient);

  private readonly apiUrl = 'http://localhost:9090/rest/orders';

  getAll(): Observable<Orders[]> {
    return this.http.get<Orders[]>(`${this.apiUrl}/list`);
  }

  update(order: OrdersReq): Observable<any> {
    return this.http.patch(`${this.apiUrl}/update`, order);
  }
}