import { Product } from "./product";

export interface CartItem {
    id: number;
    cartID: number;
    quantity: number;
    product: Product;
}
