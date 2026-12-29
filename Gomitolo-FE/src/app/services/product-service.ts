import { Service, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Product, Food, Accessory } from '../models/product';

@Service()
export class ProductService {
  private http = inject(HttpClient);
  private url = 'http://localhost:9090/rest/product/';

  list() {
    return this.http.get<Product[]>(this.url + 'list');
  }

  listBy(id?: number, name?: string, productTypeId?: number) {
    let params = new HttpParams();
    if (id !== undefined) params = params.set('id', id);
    if (name !== undefined) params = params.set('name', name);
    if (productTypeId !== undefined) params = params.set('productTypeId', productTypeId);

    return this.http.get<Product[]>(this.url + 'listBy', { params });
  }

  // returns the observable instead of subscribing here, so the component can
  // handle the result and show an error if the search fails
  filter(
    name?: string,
    code?: string,
    productType?: string,
    accessoryType?: string,
    foodType?: string,
    brand?: string,
    ageCategory?: string,
    size?: string,
    material?: string,
    color?: string,
  ) {
    let params = new HttpParams();
    if (name) params = params.set('name', name);
    if (code) params = params.set('code', code);
    if (productType) params = params.set('productType', productType);
    if (accessoryType) params = params.set('accessoryType', accessoryType);
    if (foodType) params = params.set('foodType', foodType);
    if (brand) params = params.set('brand', brand);
    if (ageCategory) params = params.set('ageCategory', ageCategory);
    if (size) params = params.set('size', size);
    if (material) params = params.set('material', material);
    if (color) params = params.set('color', color);

    return this.http.get<(Food | Accessory)[]>(this.url + 'filter', { params });
  }
}
