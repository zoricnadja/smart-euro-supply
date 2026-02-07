import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environment/environment';
import { Page } from '../models/page.model';
import {Product, ProductFilters, ProductionPoint, ProductUpdate} from '../models/product.model';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly http = inject(HttpClient);

  createProduct(product: FormData): Observable<Product> {
    return this.http.post<Product>(`${environment.apiUrl}/products`, product);
  }

  updateProduct(product: ProductUpdate): Observable<Product> {
    return this.http.put<Product>(`${environment.apiUrl}/products`, product);
  }

  updateProductImage(productId: number, formData: FormData): Observable<Product> {
    return this.http.put<Product>(`${environment.apiUrl}/products/${productId}/image`, formData);
  }

  getProducts(page: number, size: number, filters?: ProductFilters): Observable<Page<Product>> {
    let params = new HttpParams().set('page', page.toString()).set('size', size.toString());

    if (filters) {
      if (filters.search) params = params.set('search', filters.search);

      if (filters.categoryIds?.length) {
        filters.categoryIds.forEach((t) => (params = params.append('categoryIds', t)));
      }

      if (filters.isAvailable !== undefined) params = params.set('isAvailable', String(filters.isAvailable));
      if (filters.isDeleted !== undefined) params = params.set('isDeleted', String(filters.isDeleted));

      if (filters.minPrice !== undefined) params = params.set('minPrice', String(filters.minPrice));
      if (filters.maxPrice !== undefined) params = params.set('maxPrice', String(filters.maxPrice));

      if (filters.sortBy) params = params.set('sortBy', filters.sortBy);
      if (filters.sortDirection) params = params.set('sortDirection', filters.sortDirection);
    }

    return this.http.get<Page<Product>>(`${environment.apiUrl}/products`, { params });
  }

  getProductById(id: number): Observable<Product> {
    return this.http.get<Product>(`${environment.apiUrl}/products/${id}`);
  }

  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/products/${id}`);
  }

  getProductsByFactoryId(factoryId: number, page: number, size: number): Observable<Page<Product>> {
    const params = new HttpParams().set('page', page.toString()).set('size', size.toString());
    return this.http.get<Page<Product>>(`${environment.apiUrl}/factories/${factoryId}/products`, { params });
  }

  getProductionData(factoryId: number, productId: number, from: string, to: string): Observable<ProductionPoint[]> {
    const params = new HttpParams().set('factoryId', factoryId).set('from', from).set('to', to);
    return this.http.get<ProductionPoint[]>(
      `${environment.apiUrl}/products/${productId}/production-stats`,
      { params }
    );
  }
}
