import { Component, inject, OnInit } from '@angular/core';
import { DecimalPipe, DatePipe } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FoodService } from '../../services/food-service';
import { AccessoryService } from '../../services/accessory-service';
import { Food, Accessory } from '../../models/product';

@Component({
  imports: [DecimalPipe, DatePipe],
  selector: 'app-product-detail',
  styleUrl: './product-detail.css',
  templateUrl: './product-detail.html',
})
export class ProductDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private foodS = inject(FoodService);
  private accessoryS = inject(AccessoryService);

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
}
