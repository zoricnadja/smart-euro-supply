import {Factory} from './factory.model';

export interface Category {
  id: number;
  type: string;
}

export interface Product {
  id: number;
  type: string;
  description: string;
  quantity: number;
  price: number;
  weight: number;
  isAvailable: boolean;
  isDeleted: boolean;
  category: Category;
  factories?: Factory[];
  imageUrl: string;
}

export interface ProductUpdate {
  id: number;
  type: string;
  description: string;
  quantity: number;
  price: number;
  weight: number;
  isAvailable: boolean;
  categoryId: number;
  factoryIds: number[];
}

export interface ProductFilters {
  search?: string;
  categoryIds?: number[];
  isAvailable?: boolean;
  isDeleted?: boolean;
  minPrice?: number;
  maxPrice?: number;
  sortBy?: 'type' | 'category.type' | 'price' | 'quantity' | 'weight';
  sortDirection?: 'asc' | 'desc';
}

export interface ProductionPoint {
  time: string;
  value: number;
}
