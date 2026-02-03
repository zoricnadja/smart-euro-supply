import { Company } from "./company.model";
import { Product } from "./product.model";
import { User } from "./user.model";

export interface OrderItemRequest {
  productId: number;
  quantity: number;
}

export interface CreateOrderRequest {
  companyId: number;
  items: OrderItemRequest[];
}

export interface OrderItem {
  product: Product;
  quantity: number;
}

export interface Order {
  id: number;
  user: User;
  company: Company;
  orderItems: OrderItem[];
  total: number;
  date: string;
}
