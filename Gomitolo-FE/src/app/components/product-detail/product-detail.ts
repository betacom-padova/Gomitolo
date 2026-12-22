import { Component, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe, DatePipe } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { FoodService } from '../../services/food-service';
import { AccessoryService } from '../../services/accessory-service';
import { Food, Accessory } from '../../models/product';

@Component({
  imports: [DecimalPipe, DatePipe, MatButtonModule, MatIconModule],
  selector: 'app-product-detail',
  styleUrl: './product-detail.css',
  templateUrl: './product-detail.html',
})
export class ProductDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private foodS = inject(FoodService);
  private accessoryS = inject(AccessoryService);

  quantity = signal(1);

  get product(): Food | Accessory | undefined {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    return (
      this.foodS.foodList().find((p) => p.id === id) ??
      this.accessoryS.accessoryList().find((p) => p.id === id)
    );
  }

  ngOnInit(): void {
    this.foodS.list();
    this.accessoryS.list();
  }

  isFood(product: Food | Accessory): product is Food {
    return 'foodType' in product;
  }

  increment() {
    this.quantity.update((q) => q + 1);
  }

  decrement() {
    this.quantity.update((q) => Math.max(1, q - 1));
  }

  onAddToCart() {
    // TODO: collegare al carrello quando sarà pronta la logica carrello
  }
}
