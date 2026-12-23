
import { Component, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe, DatePipe } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

import { FoodService } from '../../services/food-service';
import { AccessoryService } from '../../services/accessory-service';
import { Food, Accessory } from '../../models/product';

@Component({
  imports: [
    DecimalPipe,
    DatePipe,
    MatButtonModule,
    MatIconModule
  ],
  selector: 'app-product-detail',
  styleUrl: './product-detail.css',
  templateUrl: './product-detail.html',
})
export class ProductDetail implements OnInit {

  private route = inject(ActivatedRoute);
  private router = inject(Router);

  private foodS = inject(FoodService);
  private accessoryS = inject(AccessoryService);

  quantity = signal(1);

  activeTab = signal<'cibo' | 'accessori'>('cibo');

  // =========================================
  // PRODOTTO CORRENTE
  // =========================================

  get product(): Food | Accessory | undefined {
    const id = Number(this.route.snapshot.paramMap.get('id'));

    return (
      this.foodS.foodList().find(p => p.id === id) ??
      this.accessoryS.accessoryList().find(p => p.id === id)
    );
  }

  // =========================================
  // INIZIALIZZAZIONE
  // =========================================

  ngOnInit(): void {
    this.foodS.list();
    this.accessoryS.list();

    const id = Number(this.route.snapshot.paramMap.get('id'));

    const isFood = this.foodS.foodList().some(p => p.id === id);

    this.activeTab.set(isFood ? 'cibo' : 'accessori');
  }

  // =========================================
  // NAVIGAZIONE TAB
  // =========================================

  selectTab(tab: 'cibo' | 'accessori'): void {

    this.activeTab.set(tab);

    this.router.navigate(['/negozio'], {
      queryParams: {
        categoria: tab
      }
    });
  }

  // =========================================
  // CONTROLLO TIPO PRODOTTO
  // =========================================

  isFood(product: Food | Accessory): product is Food {
    return 'foodType' in product;
  }

  // =========================================
  // QUANTITÀ
  // =========================================

  increment(): void {
    this.quantity.update(q => q + 1);
  }

  decrement(): void {
    this.quantity.update(q => Math.max(1, q - 1));
  }

  // =========================================
  // CARRELLO
  // =========================================

  onAddToCart(): void {
    // TODO: collegare alla logica del carrello
  }
}
