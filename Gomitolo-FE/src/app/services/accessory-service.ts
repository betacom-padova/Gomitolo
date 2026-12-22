import { Service, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Accessory } from '../models/product';

@Service()
export class AccessoryService {
  private http = inject(HttpClient);
  private url = 'http://localhost:9090/rest/accessory/';

  accessoryList = signal<Accessory[]>([]);
  materialList = signal<string[]>([]);
  colorList = signal<string[]>([]);

  list() {
    this.http.get<Accessory[]>(this.url + 'list').subscribe((r) => this.accessoryList.set(r));
  }

  // same idea as FoodService.listBrands(), but for "Materiale" and "Colore"
  listMaterials() {
    this.http.get<string[]>(this.url + 'materials').subscribe((r) => this.materialList.set(r));
  }

  listColors() {
    this.http.get<string[]>(this.url + 'colors').subscribe((r) => this.colorList.set(r));
  }
}
