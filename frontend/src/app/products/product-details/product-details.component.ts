import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { firstValueFrom } from 'rxjs';

import { Product } from '../../models/product.model';
import { ProductService } from '../../services/product.service';
import {
  ConfirmDialogComponent,
  ConfirmDialogData,
} from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { ProductBasicInfoDialogComponent } from '../product-basic-info-dialog/product-basic-info-dialog.component';
import { AuthService } from '../../services/auth.service';
import { UserService } from '../../services/user.service';
import {ImageUploadDialogComponent} from '../../shared/image-upload-dialog/image-upload-dialog.component';

@Component({
  selector: 'app-product-details',
  standalone: false,
  templateUrl: './product-details.component.html',
  styleUrls: ['./product-details.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductDetailsComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly productService = inject(ProductService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  product = signal<Product | null>(null);
  productId = signal<number | null>(null);
  isManagerOrSuperManager = inject(AuthService).getRole() === 'MANAGER' || inject(AuthService).getRole() === 'SUPER_MANAGER';

  constructor() {
    this.route.paramMap.subscribe((params) => {
      const id = Number(params.get('id'));
      if (!Number.isFinite(id)) return;

      this.productId.set(id);
      this.loadProduct(id);
    });
  }

  private loadProduct(id: number): void {
    this.productService.getProductById(id).subscribe({
      next: (p) => this.product.set(p),
      error: (e) => {
        console.error('Error loading product:', e);
        this.snackBar.open('Error loading product. Please try again later.');
      },
    });
  }

  openBasicInfoDialog(): void {
    const p = this.product();
    if (!p) return;

    const dialogRef = this.dialog.open(ProductBasicInfoDialogComponent, {
      width: '700px',
      data: p,
    });

    dialogRef.afterClosed().subscribe((result: Product | null | undefined) => {
      if (!result) return;
      this.product.set(result);
    });
  }

  async deleteProduct(): Promise<void> {
    const p = this.product();
    if (!p?.id) return;

    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: `Are you sure you want to delete product - ${p.type}? This action cannot be undone.`,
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

    this.productService.deleteProduct(p.id).subscribe({
      next: () => this.router.navigate(['/products']),
      error: (error) => {
        console.error('Error deleting product:', error);
        this.snackBar.open('Error deleting product. Please try again later.');
      },
    });
  }

  openImageDialog(): void {
    const p = this.product();
    if (!p?.id) return;

    const imageUrls = p.imageUrl ? [p.imageUrl] : [];

    const dialogRef = this.dialog.open(ImageUploadDialogComponent, {
      width: '700px',
      panelClass: 'image-upload-dialog',
      data: {
        imageUrls: imageUrls || [],
        maxImages: 1,
      },
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (!result) return;

      const { newFiles = [], deletedUrls = [] } = result;
      console.log(newFiles, deletedUrls);
      if (newFiles.length === 0 && deletedUrls.length === 0) return;

      this.uploadImage(newFiles, deletedUrls);
    });
  }

  uploadImage(newFiles: File[], deletedUrls: string[]): void {
    const id = this.productId();
    if (!id) return;

    const formData = new FormData();
    formData.append('newImage', newFiles[0]);
    formData.append('imageToDelete', new Blob([JSON.stringify(deletedUrls)], { type: 'application/json' }));

    this.productService.updateProductImage(id, formData).subscribe({
      next: (product) => this.product.set(product),
      error: (error) => {
        console.error('Error updating images:', error);
        this.snackBar.open('Error updating images. Please try again later.');
      },
    });
  }
}
