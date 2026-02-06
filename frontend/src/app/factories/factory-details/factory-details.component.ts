import { ChangeDetectionStrategy, Component, inject, signal, computed } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Factory, FactoryStatus } from '../../models/factory.model';
import { FactoryService } from '../../services/factory.service';
import { MatDialog } from '@angular/material/dialog';
import { firstValueFrom } from 'rxjs';
import {
  ConfirmDialogComponent,
  ConfirmDialogData,
} from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { ImageUploadDialogComponent } from '../../shared/image-upload-dialog/image-upload-dialog.component';
import { MatSnackBar } from '@angular/material/snack-bar';
import { FactoryBasicInfoDialogComponent } from '../basic-info-dialog/factory-basic-info-dialog.component';
import { Product } from '../../models/product.model';
import { ProductService } from '../../services/product.service';
import {Page} from '../../models/page.model';

@Component({
  selector: 'app-factory-details',
  standalone: false,
  templateUrl: './factory-details.component.html',
  styleUrls: ['./factory-details.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FactoryDetailsComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly factoryService = inject(FactoryService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);
  private readonly productService = inject(ProductService);

  factory = signal<Factory | null>(null);
  factoryId = signal<number | null>(null);

  products = signal<Product[]>([]);
  isLoadingProducts = signal(false);

  productsPage = signal<Page<Product> | null>(null);
  productsPageIndex = signal(0);
  productsPageSize = signal(12);

  factoryProducts = computed(() => this.products());
  productsTotal = computed(() => this.productsPage()?.totalElements ?? this.factoryProducts().length);

  factoryStatus = signal<FactoryStatus | null>(null);

  constructor() {
    this.route.paramMap.subscribe((params) => {
      const id = Number(params.get('id'));
      if (!Number.isFinite(id)) return;

      this.factoryId.set(id);
      this.loadFactory(id);
    });
  }

  private loadFactory(id: number): void {
    this.factoryService.getFactoryById(id).subscribe({
      next: (f) => {
        this.factory.set(f);
        this.loadFactoryStatus(id);
        this.productsPageIndex.set(0);
        this.loadProductsForFactory(id, 0);
      },
      error: (e) => console.error('Error loading factory:', e),
    });
  }

  private loadFactoryStatus(factoryId: number): void {
    this.factoryService.getFactoryStatusById(factoryId).subscribe({
      next: (s) => this.factoryStatus.set(s),
      error: (e) => {
        console.error('Error loading factory status:', e);
        this.factoryStatus.set(null);
      },
    });
  }

  private loadProductsForFactory(factoryId: number, pageIndex: number): void {
    this.isLoadingProducts.set(true);

    const size = this.productsPageSize();

    this.productService.getProductsByFactoryId(factoryId, pageIndex, size).subscribe({
      next: (page: Page<Product>) => {
        this.productsPage.set(page);
        this.products.set(page.content ?? []);
        this.productsPageIndex.set(page.number ?? pageIndex);
        this.isLoadingProducts.set(false);
      },
      error: (e) => {
        console.error('Error loading products for factory:', e);
        this.productsPage.set(null);
        this.products.set([]);
        this.isLoadingProducts.set(false);
      },
    });
  }

  onProductsPageChange(event: { pageIndex: number; pageSize: number }): void {
    const factoryId = this.factoryId();
    if (!factoryId) return;

    // If page size changed, reset to first page
    const sizeChanged = event.pageSize !== this.productsPageSize();
    this.productsPageSize.set(event.pageSize);

    const nextIndex = sizeChanged ? 0 : event.pageIndex;
    this.productsPageIndex.set(nextIndex);
    this.loadProductsForFactory(factoryId, nextIndex);
  }

  openImageDialog(): void {
    const f = this.factory();
    if (!f?.id) return;

    const dialogRef = this.dialog.open(ImageUploadDialogComponent, {
      width: '700px',
      panelClass: 'image-upload-dialog',
      data: {
        imageUrls: f.imageUrls || [],
      },
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (!result) return;

      const { newFiles = [], deletedUrls = [] } = result;
      if (newFiles.length === 0 && deletedUrls.length === 0) return;

      this.uploadImages(newFiles, deletedUrls);
    });
  }

  uploadImages(newFiles: File[], deletedUrls: string[]): void {
    const id = this.factoryId();
    if (!id) return;

    const formData = new FormData();
    newFiles.forEach((file) => formData.append('newImages', file));
    formData.append('imagesToDelete', new Blob([JSON.stringify(deletedUrls)], { type: 'application/json' }));

    this.factoryService.updateFactoryImages(id, formData).subscribe({
      next: (factory) => this.factory.set(factory),
      error: (error) => {
        console.error('Error updating images:', error);
        this.snackBar.open('Error updating images. Please try again later.');
      },
    });
  }

  openBasicInfoDialog(): void {
    const dialogRef = this.dialog.open(FactoryBasicInfoDialogComponent, {
      width: '700px',
      data: this.factory(),
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (!result) return;

      result.imageUrls = this.factory()!.imageUrls;
      this.factory.set(result);
    });
  }

  openProductionStats(product: Product): void {
    const f = this.factory();
    if (!f?.id || !product?.id) return;
    this.router.navigate(['/factories', f.id, 'products', product.id, 'production-stats']);
  }

  async deleteFactory(): Promise<void> {
    const f = this.factory();
    if (!f?.id) return;

    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: `Are you sure you want to delete factory - ${f.name}? This action cannot be undone.`,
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

    this.factoryService.deleteFactory(f.id).subscribe({
      next: () => this.router.navigate(['/factories']),
      error: (error) => console.error('Error deleting factory:', error),
    });
  }
}
