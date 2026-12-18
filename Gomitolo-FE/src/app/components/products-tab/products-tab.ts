import { Component, inject, signal, computed } from '@angular/core';
import { ProductCard } from '../product-card/product-card';
import { FoodService } from '../../services/food-service';
import { AccessoryService } from '../../services/accessory-service';
import { Food, Accessory, Product } from '../../models/product';

@Component({
  imports: [ProductCard],
  selector: 'app-products-tab',
  styleUrl: './products-tab.css',
  templateUrl: './products-tab.html',
})
export class ProductsTab {
  private foodS = inject(FoodService);
  private accessoryS = inject(AccessoryService);

  activeTab = signal<'cibo' | 'accessori'>('cibo');
  searchText = signal('');

  foodList = signal<Food[]>([]);
  accessoryList = signal<Accessory[]>([]);

  products = computed<Product[]>(() => {
    const list = this.activeTab() === 'cibo' ? this.foodList() : this.accessoryList();
    const search = this.searchText().trim().toLowerCase();
    return search ? list.filter((p) => p.name.toLowerCase().includes(search)) : list;
  });

  constructor() {
    this.loadFood();
    this.loadAccessory();
  }

  loadFood() {
    this.foodS.list().subscribe((list) => this.foodList.set(list));
  }

  loadAccessory() {
    this.accessoryS.list().subscribe((list) => this.accessoryList.set(list));
  }

  selectTab(tab: 'cibo' | 'accessori') {
    this.activeTab.set(tab);
  }
}
