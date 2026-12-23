import { Service, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Food } from '../models/product';

@Service()
export class FoodService {
  private http = inject(HttpClient);
  private url = 'http://localhost:9090/rest/food/';

  foodList = signal<Food[]>([]);
  brandList = signal<string[]>([]);

  list() {
    this.http.get<Food[]>(this.url + 'list').subscribe((r) => this.foodList.set(r));
  }

  // fills brandList with the real brands in the db, used for the "Marca" filter options
  listBrands() {
    this.http.get<string[]>(this.url + 'brands').subscribe((r) => this.brandList.set(r));
  }
}
