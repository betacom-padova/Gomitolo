import { Component, input, output } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { Product } from '../../models/product';

@Component({
  imports: [DecimalPipe],
  selector: 'app-product-card',
  styleUrl: './product-card.css',
  templateUrl: './product-card.html',
})
export class ProductCard {
  product = input.required<Product>();
  addToCart = output<Product>();

  onAddToCart() {
    this.addToCart.emit(this.product());
  }
}
