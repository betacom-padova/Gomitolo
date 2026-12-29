// import { Component, inject, signal } from '@angular/core';
// import { MatCardModule } from '@angular/material/card';
// import { MatFormFieldModule } from '@angular/material/form-field';
// import { MatSelectModule } from '@angular/material/select';
// import { MatIcon } from '@angular/material/icon';
// import { FormsModule } from '@angular/forms';
// import { ProductService } from '../../services/product-service';
// import { MatInputModule } from '@angular/material/input';
// import { MatButtonModule } from '@angular/material/button';
// import { MatIconModule } from '@angular/material/icon';
// import { MatTooltipModule } from '@angular/material/tooltip';
// import { AuthService } from '../../services/auth-service';
// import { Accessory, Food, Product } from '../../models/product';
// import { CurrencyPipe } from '@angular/common';
// import { MatDividerModule } from '@angular/material/divider';

// @Component({
//   imports: [
//     MatCardModule,
//     MatFormFieldModule,
//     MatSelectModule,
//     MatIcon,
//     FormsModule,
//     MatInputModule,
//     MatButtonModule,
//     MatIconModule,
//     MatTooltipModule,
//     CurrencyPipe,
//     MatDividerModule,
//   ],
//   standalone: true,
//   selector: 'app-manage-shop',
//   styleUrl: './manage-shop.css',
//   templateUrl: './manage-shop.html',
// })
// export class ManageShop {
//   private readonly productS = inject(ProductService);
//   private readonly auth = inject(AuthService);

//   name: string | null = null;
//   productCode: string | null = null;
//   productType: string | null = null;
//   accessoryType: string | null = null;
//   foodType: string | null = null;
//   brand: string | null = null;
//   age: string | null = null;
//   products = signal<(Food | Accessory)[]>([]);

//   productTypes = ['FOOD', 'ACCESSORY'];
//   accessoryTypes = ['COLLAR', 'TOY', 'BED', 'SCRATCHING_POST', 'CARRIER'];
//   foodTypes = ['DRY', 'WET'];
//   ageCategories = ['KITTEN', 'ADULT', 'SENIOR'];

//   search(): void {
//     this.productS
//       .filter(
//         this.name?.trim() || undefined,
//         this.productCode?.trim() || undefined,
//         this.productType || undefined,
//         this.accessoryType || undefined,
//         this.foodType || undefined,
//         this.brand?.trim() || undefined,
//         this.age || undefined,
//       )
//       .subscribe({
//         next: (products) => {
//           this.products.set(products);
//         },
//         error: (error) => {
//           console.error('Errore durante la ricerca:', error);
//         },
//       });
//   }

//   // COMPONENT INITIALIZATION

//   ngOnInit(): void {
//     this.productS.list().subscribe({
//       next: (products) => {
//         this.products.set(products);
//       },
//       error: (error) => {
//         console.error('ERRORE HTTP:', error);
//       },
//     });
//   }

//   newProduct() {}

//   editProduct(product: Food | Accessory): void {
//     console.log('Modifica:', product);
//   }

//   deleteProduct(product: Food | Accessory): void {
//     console.log('Elimina:', product);
//   }

//   resetFilters(): void {
//     this.name = null;
//     this.productCode = null;
//     this.productType = null;
//     this.accessoryType = null;
//     this.foodType = null;
//     this.brand = null;
//     this.age = null;

//     this.search();
//   }
// }
