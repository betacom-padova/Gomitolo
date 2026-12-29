import { Component, computed, DestroyRef, effect, inject, OnInit, signal } from '@angular/core';
import { CartService } from '../../services/cart-service';
import { CurrencyPipe } from '@angular/common';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { CartItem } from '../../models/cart-item';
import { AuthService } from '../../services/auth-service';
import { catchError, concatMap, debounceTime, EMPTY, finalize, groupBy, mergeMap, pipe, Subject, takeUntil } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatButtonModule } from '@angular/material/button';
import { CartItemDeleteDialog } from '../../dialogs/cart-item-delete-dialog/cart-item-delete-dialog';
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
  private readonly dialog = inject(MatDialog);

  private readonly quantityChanges$ = new Subject<CartItem>();

  readonly currentUser = this.authService.currentUser;
  readonly cart = this.cartService.cart;
  readonly loading = this.cartService.loading;
  readonly error = this.cartService.error;

  readonly itemsToDelete = signal<ReadonlySet<number>>(new Set());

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
        error:() => {}
      });
  }

    changeQuantity(item: CartItem, change: number): void{
      const newQuantity = item.quantity + change;
      if (newQuantity < 1) return;
      if (this.itemsToDelete().has(item.id)) return;
      //Aggiorna stato FE
      this.cartService.setLocalQuantity(item.id, newQuantity);
      //Aggiornamento in attesa del BE
      this.quantityChanges$.next({...item, quantity: newQuantity});
    }

      removeItem(item: CartItem): void{
      if (this.itemsToDelete().has(item.id)) return;
      const dialogRef = this.dialog.open(
        CartItemDeleteDialog,
        {
          width: '400px',
          maxWidth: '90vw',
          data:{
            productName: item.product.name
          }
        }
      );
      
      dialogRef.afterClosed()
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(confirmed =>{
          if (!confirmed) return;
          //Blocca l'interazione con l'articolo durante la richiesta HTTP
          this.itemsToDelete.update(ids => new Set(ids).add(item.id));

          this.cartService.deleteItem(item.id)
            .pipe(
              finalize(() => this.releaseItem(item.id)),
              takeUntilDestroyed(this.destroyRef)
            )
            .subscribe({
              error: () => {
                const user = this.currentUser();
                if (user) this.loadCart(user.idUser);
              }
            });
        });
    }

  private releaseItem(itemID: number): void{
    this.itemsToDelete.update(ids=>{
      const updated = new Set(ids);
      updated.delete(itemID);
      return updated;
    })
  }
}
