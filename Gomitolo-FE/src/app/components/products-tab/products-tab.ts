import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { ProductCard } from '../product-card/product-card';
import { FoodService } from '../../services/food-service';
import { AccessoryService } from '../../services/accessory-service';
import { Product } from '../../models/product';

@Component({
  imports: [ProductCard, FormsModule, MatFormFieldModule, MatSelectModule],
  selector: 'app-products-tab',
  styleUrl: './products-tab.css',
  templateUrl: './products-tab.html',
})
export class ProductsTab implements OnInit {
  private foodS = inject(FoodService);
  private accessoryS = inject(AccessoryService);

  activeTab = signal<'cibo' | 'accessori'>('cibo');

  searchText: string = '';
  foodTypeFilter: string = '';
  brandFilter: string = '';
  ageCategoryFilter: string = '';

  foodTypeLabels: Record<string, string> = { DRY: 'Secco', WET: 'Umido' };
  ageCategoryLabels: Record<string, string> = { KITTEN: 'Cucciolo', ADULT: 'Adulto', SENIOR: 'Senior' };

  get foodList() {
    return this.foodS.foodList();
  }

  get accessoryList() {
    return this.accessoryS.accessoryList();
  }

  foodTypes = computed(() => [...new Set(this.foodS.foodList().map((f) => f.foodType))]);
  brands = computed(() => [...new Set(this.foodS.foodList().map((f) => f.brand))]);
  ageCategories = computed(() => [...new Set(this.foodS.foodList().map((f) => f.ageCategory))]);

  get hasActiveFilters() {
    return !!this.searchText || !!this.foodTypeFilter || !!this.brandFilter || !!this.ageCategoryFilter;
  }

  get products(): Product[] {
    const search = this.searchText.trim().toLowerCase();

    if (this.activeTab() === 'accessori') {
      const list = this.accessoryList;
      return search ? list.filter((p) => p.name.toLowerCase().includes(search)) : list;
    }

    let list = this.foodList;
    if (search) list = list.filter((p) => p.name.toLowerCase().includes(search));
    if (this.foodTypeFilter) list = list.filter((p) => p.foodType === this.foodTypeFilter);
    if (this.brandFilter) list = list.filter((p) => p.brand === this.brandFilter);
    if (this.ageCategoryFilter) list = list.filter((p) => p.ageCategory === this.ageCategoryFilter);
    return list;
  }

  ngOnInit(): void {
    this.foodS.list();
    this.accessoryS.list();
  }

  selectTab(tab: 'cibo' | 'accessori') {
    this.activeTab.set(tab);
  }

  clearFilters() {
    this.searchText = '';
    this.foodTypeFilter = '';
    this.brandFilter = '';
    this.ageCategoryFilter = '';
  }
}
