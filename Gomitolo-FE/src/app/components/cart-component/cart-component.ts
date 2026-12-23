import { Component, computed, inject, signal } from '@angular/core';
import { CartService } from '../../services/cart-service';
import { HttpErrorResponse } from '@angular/common/http';
import { Cart } from '../../models/cart';
import { CurrencyPipe } from '@angular/common';

@Component({
  imports: [CurrencyPipe],
  selector: 'app-cart-component',
  styleUrl: './cart-component.css',
  templateUrl: './cart-component.html',
})
export class CartComponent {
  private readonly cartService = inject(CartService);
  cart = signal<Cart|null>(null);
  loading = signal<boolean>(false);
  error = signal<string|null>(null);
  total = computed(()=>{
    const currentCart = this.cart();
    if (!currentCart) {return 0;}
    return currentCart.items.reduce(
      (sum, item) => sum + item.product.price * item.quantity, 
      0
    );
  })
  
  loadCart():void {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.getMyCart().subscribe({
      next: (response: Cart) =>{
        this.cart.set(response);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        if (err.status ===401) {
          this.error.set("Manca effetturare il login.");
        }else if (err.status === 403) {
          this.error.set("Senza permessi necessari.");
        }else{
          this.error.set('Errore durante il recupero del carrello.');
        }
      }
    })
  }
}
