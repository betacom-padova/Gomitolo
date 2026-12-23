export interface Orders {
  id: number;
  createdAt: string;
  status: OrderStatus;
  total: number;
  paymentMethod: string;
  shippingAddress: string;
}

export type OrderStatus =
  | 'PENDING'
  | 'CONFIRMED'
  | 'PROCESSING'
  | 'SHIPPED'
  | 'DELIVERED'
  | 'CANCELLED';

export interface OrdersReq {
  id?: number;
  userID?: number;
  status?: OrderStatus;
  paymentMethod?: string;
  shippingAddress?: string;
}