import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  DestroyRef,
  inject,
  signal,
} from '@angular/core';
import { Router } from '@angular/router';
import { debounceTime, distinctUntilChanged, firstValueFrom, Subject } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatDialog } from '@angular/material/dialog';
import {
  ConfirmDialogComponent,
  ConfirmDialogData,
} from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { Product, ProductFilters, Category } from '../../models/product.model';
import { ProductService } from '../../services/product.service';
import { CategoryService } from '../../services/category.service';

@Component({
  selector: 'app-product-list',
  standalone: false,
  templateUrl: './product-list.component.html',
  styleUrl: './product-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductListComponent {
  private readonly router = inject(Router);
  private readonly productService = inject(ProductService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);
  private readonly categoryService = inject(CategoryService);

  products = signal<Product[]>([]);

  pageSize = 10;
  currentPage = 0;
  totalPages = 0;
  totalItems = 0;

  filters: ProductFilters = {
    sortBy: 'type',
    sortDirection: 'asc',
  };

  searchTerm = signal('');

  minPrice = signal<number | null>(null);
  maxPrice = signal<number | null>(null);

  categories = signal<Category[]>([]);
  selectedCategoryIds = signal<number[]>([]);

  isAvailableFilter = signal<boolean | null>(null); // null = all

  private readonly searchSubject = new Subject<string>();
  private readonly rangeFilterSubject = new Subject<void>();

  constructor() {
    this.searchSubject
      .pipe(debounceTime(400), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((term) => {
        this.filters.search = term || undefined;
        this.currentPage = 0;
        this.loadProducts();
      });

    this.rangeFilterSubject
      .pipe(debounceTime(250), takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.applyRangeFiltersToQuery();
        this.currentPage = 0;
        this.loadProducts();
      });

    this.loadCategories();
    this.loadProducts();
  }

  parseNumberInput(valueAsNumber: number): number | null {
    return Number.isFinite(valueAsNumber) ? valueAsNumber : null;
  }

  private loadCategories(): void {
    this.categoryService.getCategories().subscribe({
      next: (cats) => this.categories.set(cats),
      error: (e) => console.error('Error loading categories:', e),
    });
  }

  private loadProducts(): void {
    // Always keep query filters in sync with local range signals
    this.applyRangeFiltersToQuery();

    const types = this.selectedCategoryIds();
    this.filters.categoryIds = types.length ? types : undefined;

    const isAvailable = this.isAvailableFilter();
    if (isAvailable === null) {
      this.filters.isAvailable = undefined;
    } else {
      this.filters.isAvailable = isAvailable;
    }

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

  private applyRangeFiltersToQuery(): void {
    const minP = this.minPrice();
    const maxP = this.maxPrice();

    this.filters.minPrice = minP ?? undefined;
    this.filters.maxPrice = maxP ?? undefined;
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

  onRangeFilterChange(): void {
    this.rangeFilterSubject.next();
  }

  onCategoryTypesChange(types: number[]): void {
    this.selectedCategoryIds.set(types);
    this.currentPage = 0;
    this.loadProducts();
  }

  onIsAvailableChange(v: boolean | null): void {
    this.isAvailableFilter.set(v);
    this.currentPage = 0;
    this.loadProducts();
  }

  private clearRangeSignals(): void {
    this.minPrice.set(null);
    this.maxPrice.set(null);
  }

  clearFilters(): void {
    this.searchTerm.set('');
    this.clearRangeSignals();
    this.selectedCategoryIds.set([]);
    this.isAvailableFilter.set(null);

    this.filters = {
      sortBy: 'type',
      sortDirection: 'asc',
    };

    this.currentPage = 0;
    this.loadProducts();
  }

  goToDetails(id: number): void {
    this.router.navigate(['/products', id]);
  }

  createNewProduct(): void {
    this.router.navigate(['/products/new']);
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

  async delete(index: number): Promise<void> {
    const product = this.products()[index];
    if (!product?.id) return;

    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: `Are you sure you want to delete product - ${product.type}? This action cannot be undone.`,
      confirmText: 'Delete',
      cancelText: 'Cancel',
    };

    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      width: '420px',
      data,
      disableClose: true,
    });

    const confirmed = await firstValueFrom(dialogRef.afterClosed());
    if (!confirmed) return;

    this.productService.deleteProduct(product.id).subscribe({
      next: () => this.loadProducts(),
      error: (error) => console.error('Error deleting product:', error),
    });
  }
}
