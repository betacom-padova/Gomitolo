import { ProductType } from "./product-type";

export interface Product {
  id: number;
  code: string;
  name: string;
  description: string;
  price: number;
  imageUrl: string;
  productType: ProductType; 
}

export interface Food extends Product {
  foodType: string;
  expirationDate: string;
  weight: number;
  brand: string;
  ageCategory: string;
}

export interface Accessory extends Product {
  material: string;
  accessoryType: string;
  size: string;
  color: string;
}
