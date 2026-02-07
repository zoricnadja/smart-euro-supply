import { Component, OnInit, ChangeDetectionStrategy, inject, signal, ChangeDetectorRef } from '@angular/core';
import { FormBuilder, Validators, FormGroup } from '@angular/forms';
import { ProductService } from '../../services/product.service';
import { CompanyService } from '../../services/company.service';
import { OrderService } from '../../services/order.service';
import { Product, ProductFilters } from '../../models/product.model';
import { Company } from '../../models/company.model';
import { debounceTime, distinctUntilChanged, Subject } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DestroyRef } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { Router } from '@angular/router';

export interface BasketItem {
  product: Product;
  quantity: number;
}

@Component({
  selector: 'app-create-order',
  standalone: false,
  templateUrl: './create-order.component.html',
  styleUrls: ['./create-order.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class CreateOrderComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly productService = inject(ProductService);
  private readonly companyService = inject(CompanyService);
  private readonly orderService = inject(OrderService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly snackBar = inject(MatSnackBar);
  private readonly destroyRef = inject(DestroyRef);
    private readonly router = inject(Router);

  // Products
  products = signal<Product[]>([]);
  pageSize = 12;
  currentPage = 0;
  totalPages = 0;
  totalItems = 0;

  filters: ProductFilters = {
    sortBy: 'type',
    sortDirection: 'asc',
  };
  searchTerm = signal('');
  private readonly searchSubject = new Subject<string>();

  // Basket
  basket = signal<BasketItem[]>([]);
  showCheckout = signal(false);
  companies: Company[] = [];

  // Forms
  checkoutForm!: FormGroup;
  submitting = false;

  constructor() {
    this.searchSubject
      .pipe(debounceTime(400), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((term) => {
        this.filters.search = term || undefined;
        this.currentPage = 0;
        this.loadProducts();
      });
  }

  ngOnInit(): void {
    this.loadProducts();
    this.companyService.getActiveCompanies(0, 100).subscribe((p: any) => {
      this.companies = p.content.filter((c: Company) => c.status === 'ACTIVE');
      this.cdr.detectChanges();
    });

    this.checkoutForm = this.fb.group({
      companyId: [null, Validators.required],
    });
  }

  private loadProducts(): void {
    this.productService.getProducts(this.currentPage, this.pageSize, this.filters).subscribe({
      next: (page) => {
        this.products.set(page.content);
        this.totalItems = page.totalElements;
        this.totalPages = page.totalPages;
        this.cdr.detectChanges();
      },
      error: (error) => console.error('Error loading products:', error),
    });
  }

  onSearchChange(searchTerm: string): void {
    this.searchTerm.set(searchTerm);
    this.searchSubject.next(searchTerm);
  }

  clearSearch(): void {
    this.searchTerm.set('');
    this.onSearchChange('');
  }

  onSortChange(sortBy: ProductFilters['sortBy']): void {
    if (!sortBy) return;
    if (this.filters.sortBy === sortBy) {
      this.filters.sortDirection = this.filters.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.filters.sortBy = sortBy;
      this.filters.sortDirection = 'asc';
    }
    this.currentPage = 0;
    this.loadProducts();
  }

  toggleSortDirection(): void {
    this.filters.sortDirection = this.filters.sortDirection === 'asc' ? 'desc' : 'asc';
    this.loadProducts();
  }

  clearFilters(): void {
    this.searchTerm.set('');
    this.filters = {
      sortBy: 'type',
      sortDirection: 'asc',
    };
    this.currentPage = 0;
    this.loadProducts();
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadProducts();
    }
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadProducts();
    }
  }

  addToBasket(product: Product): void {
    const existing = this.basket().find((b) => b.product.id === product.id);
    if (existing) {
      existing.quantity++;
    } else {
      this.basket.update((b) => [...b, { product, quantity: 1 }]);
    }
    this.cdr.detectChanges();
  }

  removeFromBasket(productId: number): void {
    this.basket.update((b) => b.filter((item) => item.product.id !== productId));
    this.cdr.detectChanges();
  }

  updateQuantity(productId: number, quantity: number): void {
    if (quantity <= 0) {
      this.removeFromBasket(productId);
    } else {
      const item = this.basket().find((b) => b.product.id === productId);
      if (item) item.quantity = quantity;
      this.cdr.detectChanges();
    }
  }

  
    goToDetails(id: number): void {
        this.router.navigate(['/products', id]);
    }

  getBasketTotal(): number {
    return this.basket().reduce((sum, item) => sum + (item.product.price * item.quantity), 0);
  }

  getBasketItemCount(): number {
    return this.basket().reduce((count, item) => count + item.quantity, 0);
  }

  proceedToCheckout(): void {
    if (this.basket().length === 0) {
      this.snackBar.open('Basket is empty', 'Close', { duration: 2000 });
      return;
    }
    this.showCheckout.set(true);
  }

  backToProducts(): void {
    this.showCheckout.set(false);
  }

  submitOrder(): void {
    if (this.checkoutForm.invalid || this.basket().length === 0) return;

    this.submitting = true;
    const payload = {
      companyId: this.checkoutForm.value.companyId,
      items: this.basket().map((b) => ({ productId: b.product.id, quantity: b.quantity })),
    };

    this.orderService.createOrder(payload).subscribe({
      next: () => {
        this.snackBar.open('Order placed successfully! PDF invoice will be sent to your email.', 'Close', { duration: 4000 });
        this.basket.set([]);
        this.checkoutForm.reset();
        this.showCheckout.set(false);
        this.submitting = false;
        this.loadProducts();
        this.cdr.detectChanges();
      },
      error: (error) => {
        this.snackBar.open(`Error placing order: ${error.error}`, 'Close', { duration: 4000 });
        this.submitting = false;
        this.cdr.detectChanges();
      },
    });
  }
}
