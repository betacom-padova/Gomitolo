import { Service, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Accessory } from '../models/product';

@Service()
export class AccessoryService {
  private http = inject(HttpClient);
  private url = 'http://localhost:9090/rest/accessory/';

  accessoryList = signal<Accessory[]>([]);

  list() {
    this.http.get<Accessory[]>(this.url + 'list').subscribe((r) => this.accessoryList.set(r));
  }
}
