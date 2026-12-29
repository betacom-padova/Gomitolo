import { Component, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';

export interface CartItemDeleteDialog{
  productName: string;
}

@Component({
  imports: [MatDialogModule, MatButtonModule],
  selector: 'app-cart-item-delete-dialog',
  styleUrl: './cart-item-delete-dialog.css',
  templateUrl: './cart-item-delete-dialog.html',
})
export class CartItemDeleteDialog {
  readonly data = inject<CartItemDeleteDialog>(MAT_DIALOG_DATA);
}
