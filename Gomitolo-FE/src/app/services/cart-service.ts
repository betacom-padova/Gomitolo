import { inject, Service } from '@angular/core';
import { Observable } from 'rxjs';
import { Cart } from '../models/cart';
import { HttpClient } from '@angular/common/http';

@Service()
export class CartService {
  private http = inject(HttpClient);
  private url = 'http://localhost:9090/rest/cart/';

  getMyCart(){
    return this.http.get<Cart>(this.url+ 'my-cart')
  }
}
