import { inject, Injectable, Service, signal } from '@angular/core';
import { catchError, finalize, Observable, tap, throwError } from 'rxjs';
import { Cart } from '../models/cart';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Response } from '../models/response';
import { CartItem } from '../models/cart-item';

@Injectable({
  providedIn: 'root'
})
export class CartService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/cart`;

  private readonly cartSignal = signal<Cart|null>(null);
  readonly cart = this.cartSignal.asReadonly();

  private readonly loadingSignal = signal(false);
  readonly loading = this.loadingSignal.asReadonly();

  private readonly errorSignal = signal<string|null>(null);
  readonly error = this.errorSignal.asReadonly();

  addItem(req: CartItem): Observable<Response>{
    return this.http.post<Response>(
      `${this.url}/createItem`,
      req,
      {withCredentials: environment.withCredentials}
    );
  }

  updateItem(req: CartItem): Observable<Response>{
    return this.http.patch<Response>(
      `${this.url}/updateItem`,
      req,
      {withCredentials: environment.withCredentials}
    ).pipe(
      tap(()=>{
        this.cartSignal.update(cart =>{
          if (!cart) return null;
          return {
            ...cart,
            items: cart.items.map(
              item => item.id === req.id
              ? {...item, quantity: req.quantity}
              :item
              )
          };
        });
      }),
      catchError((err: HttpErrorResponse)=>{
      this.errorSignal.set('Errore durante l\'aggionamento');
      return throwError(()=> err);
      })
    )
    
  }

  deleteItem(id:number): Observable<Response>{
    return this.http.delete<Response>(
      `${this.url}/deleteItem/${id}`,
      {withCredentials: environment.withCredentials}
    ).pipe(
      tap(()=>{
        this.cartSignal.update(cart => {
          if(!cart) return null;
          return {
            ...cart,
            items: cart.items.filter(item => item.id !== id)
          };
        });
      }),
      catchError((err:HttpErrorResponse)=>{
        this.errorSignal.set('Errore durante l\'eliminazione');
        return throwError(() => err);
      })
    )
  }

  getMyCart(userID: number): Observable<Cart>{
    this.loadingSignal.set(true);
    this.errorSignal.set(null);

    return this.http.get<Cart>(
      `${this.url}/my-cart`,
      {
        params: {userID},
        withCredentials: environment.withCredentials
      }
    ).pipe(
      tap((cart) => {
        this.cartSignal.set(cart);
      }),
      catchError((err: HttpErrorResponse) =>{
        this.errorSignal.set('Errore durante il recupero del carrello');
        return throwError(()=> err);
      }),
      finalize(()=> this.loadingSignal.set(false))
    );
  }

  clearCart(): void{
    this.cartSignal.set(null);
    this.errorSignal.set(null);
  }

  setLocalQuantity(itemID: number, quantity: number): void{
    this.cartSignal.update(cart => {
      if(!cart) return null;
      return {
        ...cart,
        items: cart.items.map(item =>
          item.id === itemID
            ? {...item, quantity}
            :item
        )
      };
    });
  }

}
