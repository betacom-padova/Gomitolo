import { Service, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Food } from '../models/product';

@Service()
export class FoodService {
  private http = inject(HttpClient);
  private url = 'http://localhost:9090/rest/food/';

  foodList = signal<Food[]>([]);

  list() {
    this.http.get<Food[]>(this.url + 'list').subscribe((r) => this.foodList.set(r));
  }
}
