import { Component, computed, DestroyRef, effect, inject, OnInit } from '@angular/core';
import { CartService } from '../../services/cart-service';
import { CurrencyPipe } from '@angular/common';
import { CartItem } from '../../models/cart-item';
import { AuthService } from '../../services/auth-service';
import { catchError, concatMap, debounceTime, EMPTY, groupBy, mergeMap, Subject, takeUntil } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
@Component({
  imports: [CurrencyPipe],
  selector: 'app-cart-component',
  styleUrl: './cart-component.css',
  templateUrl: './cart-component.html',
})
export class CartComponent{
  constructor(){
    this.quantityChanges$
      .pipe(
        groupBy(item => item.id),
        mergeMap(itemChanges$ =>
          itemChanges$.pipe(
            debounceTime(700),
            concatMap(item =>
              this.cartService.updateItem(item)
                .pipe(
                  catchError(() => {
                    const user = this.currentUser();
                    if (user) {
                      this.loadCart(user.idUser);
                    }
                    return EMPTY;
                  })
                )
            )
          )
        ),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe();
  }

  private readonly cartService = inject(CartService);
  private readonly authService = inject(AuthService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly quantityChanges$ = new Subject<CartItem>();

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

  private readonly quantitySync = this.quantityChanges$
    .pipe(
      groupBy(item => item.id),
      mergeMap(itemChanges$ =>
        itemChanges$.pipe(
          debounceTime(700),
          concatMap(item =>
            this.cartService.updateItem(item).pipe(
              catchError(() => {
                const user = this.currentUser();
                if (user) {
                  this.loadCart(user.idUser);
                }
                return EMPTY;
              })
            )
          )
        )
      ),
      takeUntilDestroyed(this.destroyRef)
    )
    .subscribe();

    changeQuantity(item: CartItem, change: number): void{
      const newQuantity = item.quantity + change;
      if (newQuantity < 1) return;
      //Aggiorna stato FE
      this.cartService.setLocalQuantity(item.id, newQuantity);
      //Aggiornamento in attesa del BE
      this.quantityChanges$.next({...item, quantity: newQuantity});
    }
}
