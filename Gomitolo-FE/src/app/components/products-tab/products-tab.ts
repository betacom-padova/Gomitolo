import { Component, inject, signal, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { ProductCard } from '../product-card/product-card';
import { FoodService } from '../../services/food-service';
import { AccessoryService } from '../../services/accessory-service';
import { ProductService } from '../../services/product-service';
import { Food, Accessory } from '../../models/product';

@Component({
  imports: [ProductCard, FormsModule, MatFormFieldModule, MatSelectModule],
  selector: 'app-products-tab',
  styleUrl: './products-tab.css',
  templateUrl: './products-tab.html',
})
export class ProductsTab implements OnInit {
  private foodS = inject(FoodService);
  private accessoryS = inject(AccessoryService);
  private productS = inject(ProductService);
  private route = inject(ActivatedRoute);

  activeTab = signal<'cibo' | 'accessori'>('cibo');

  searchText: string = '';
  foodTypeFilter: string = '';
  brandFilter: string = '';
  ageCategoryFilter: string = '';
  accessoryTypeFilter: string = '';
  sizeFilter: string = '';
  materialFilter: string = '';
  colorFilter: string = '';

  foodTypeLabels: Record<string, string> = { DRY: 'Secco', WET: 'Umido' };
  ageCategoryLabels: Record<string, string> = { KITTEN: 'Cucciolo', ADULT: 'Adulto', SENIOR: 'Senior' };
  accessoryTypeLabels: Record<string, string> = {
    COLLAR: 'Collare',
    TOY: 'Giocattolo',
    BED: 'Cuccia',
    SCRATCHING_POST: 'Tiragraffi',
    CARRIER: 'Trasportino',
  };
  sizeLabels: Record<string, string> = { SMALL: 'Piccola', MEDIUM: 'Media', LARGE: 'Grande' };

  foodTypes = Object.keys(this.foodTypeLabels);
  ageCategories = Object.keys(this.ageCategoryLabels);
  accessoryTypes = Object.keys(this.accessoryTypeLabels);
  sizes = Object.keys(this.sizeLabels);

  // options for the filter dropdowns, loaded once in ngOnInit and kept in the services
  get brands() {
    return this.foodS.brandList();
  }

  get materials() {
    return this.accessoryS.materialList();
  }

  get colors() {
    return this.accessoryS.colorList();
  }

  get hasActiveFilters() {
    return (
      !!this.searchText ||
      !!this.foodTypeFilter ||
      !!this.brandFilter ||
      !!this.ageCategoryFilter ||
      !!this.accessoryTypeFilter ||
      !!this.sizeFilter ||
      !!this.materialFilter ||
      !!this.colorFilter
    );
  }

  products = signal<(Food | Accessory)[]>([]);

  ngOnInit(): void {
    this.foodS.listBrands();
    this.accessoryS.listMaterials();
    this.accessoryS.listColors();

    // opens on the right tab when coming here from the product detail page
    const categoria = this.route.snapshot.queryParamMap.get('categoria');
    if (categoria === 'cibo' || categoria === 'accessori') {
      this.activeTab.set(categoria);
    }

    this.loadProducts();
  }

  selectTab(tab: 'cibo' | 'accessori') {
    this.activeTab.set(tab);
    this.loadProducts();
  }

  clearFilters() {
    this.searchText = '';
    this.foodTypeFilter = '';
    this.brandFilter = '';
    this.ageCategoryFilter = '';
    this.accessoryTypeFilter = '';
    this.sizeFilter = '';
    this.materialFilter = '';
    this.colorFilter = '';
    this.loadProducts();
  }

  loadProducts() {
    const isFood = this.activeTab() === 'cibo';
    const productType = isFood ? 'FOOD' : 'ACCESSORY';

    // only send the filters that make sense for the active tab,
    // the others stay in the ui but are not applied to the search
    this.productS
      .filter(
        this.searchText || undefined,
        undefined,
        productType,
        isFood ? undefined : this.accessoryTypeFilter || undefined,
        isFood ? this.foodTypeFilter || undefined : undefined,
        isFood ? this.brandFilter || undefined : undefined,
        isFood ? this.ageCategoryFilter || undefined : undefined,
        isFood ? undefined : this.sizeFilter || undefined,
        isFood ? undefined : this.materialFilter || undefined,
        isFood ? undefined : this.colorFilter || undefined,
      )
      .subscribe({
        next: (products) => this.products.set(products),
        error: (error) => console.error('Errore durante la ricerca prodotti:', error),
      });
  }
}
