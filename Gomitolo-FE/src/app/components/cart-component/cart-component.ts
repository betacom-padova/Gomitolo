import { Component, computed, effect, inject, OnInit } from '@angular/core';
import { CartService } from '../../services/cart-service';
import { CurrencyPipe } from '@angular/common';
import { CartItem } from '../../models/cart-item';
import { AuthService } from '../../services/auth-service';

@Component({
  imports: [CurrencyPipe],
  selector: 'app-cart-component',
  styleUrl: './cart-component.css',
  templateUrl: './cart-component.html',
})
export class CartComponent{
  private readonly cartService = inject(CartService);
  private readonly authService = inject(AuthService);

  readonly currentUser = this.authService.currentUser;
  readonly cart = this.cartService.cart;
  readonly loading = this.cartService.loading;
  readonly error = this.cartService.error;

  readonly total = computed(()=>{
    const items = this.cart()?.items??[];
    return items.reduce(
      (sum, item) => sum + this.subtotal(item), 
      0
    );
  });

  subtotal(item: CartItem):number {
    return item.product.price * item.quantity;
  }

  private readonly loadCartEffect = effect(()=>{
    const user = this.currentUser();
    if(!user) return;
    this.loadCart(user.idUser);
  })
  
  loadCart(userID: number):void {
    this.cartService.getMyCart(userID)
      .subscribe({
        error:(err) => {}
      });
  }
}
