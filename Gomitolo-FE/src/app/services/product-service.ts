import { Service, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Product } from '../models/product';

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
}
