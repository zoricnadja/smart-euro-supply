import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import {Category, Product, ProductUpdate} from '../../models/product.model';
import { Factory } from '../../models/factory.model';
import { CategoryService } from '../../services/category.service';
import { FactoryService } from '../../services/factory.service';
import { ProductService } from '../../services/product.service';

@Component({
  selector: 'app-product-basic-info-dialog',
  standalone: false,
  templateUrl: './product-basic-info-dialog.component.html',
  styleUrls: ['./product-basic-info-dialog.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProductBasicInfoDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly productService = inject(ProductService);
  private readonly categoryService = inject(CategoryService);
  private readonly factoryService = inject(FactoryService);
  private readonly dialogRef = inject(MatDialogRef<ProductBasicInfoDialogComponent>);
  private readonly destroyRef = inject(DestroyRef);

  readonly data = inject<Product>(MAT_DIALOG_DATA);

  categories = signal<Category[]>([]);
  factories = signal<Factory[]>([]);

  form = this.fb.group({
    type: [this.data.type, [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
    description: [this.data.description, [Validators.required, Validators.minLength(2), Validators.maxLength(500)]],
    categoryId: [this.data.category.id, [Validators.required]],
    factoryIds: [(this.data.factories ?? []).map((f) => f.id), [Validators.required]],
    quantity: [this.data.quantity, [Validators.required, Validators.min(0)]],
    price: [this.data.price, [Validators.required, Validators.min(0)]],
    weight: [this.data.weight, [Validators.required, Validators.min(0)]],
    isAvailable: [this.data.isAvailable, [Validators.required]],
  });

  constructor() {
    this.categoryService
      .getCategories()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (cats) => this.categories.set(cats),
        error: (e) => console.error('Error loading categories:', e),
      });

    this.factoryService
      .getFactories(0, 100)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (f) => this.factories.set(f.content),
        error: (e) => console.error('Error loading factories:', e),
      });
  }

  close(): void {
    this.dialogRef.close();
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const v = this.form.getRawValue();

    const productUpdate: ProductUpdate = {
      id: this.data.id,
      type: v.type!,
      description: v.description!,
      quantity: Number(v.quantity),
      price: Number(v.price),
      weight: Number(v.weight),
      isAvailable: !!v.isAvailable,
      categoryId: Number(v.categoryId),
      factoryIds: (v.factoryIds)!.map((f) => Number(f)),
    };

    this.productService.updateProduct(productUpdate).subscribe({
      next: (p) => this.dialogRef.close(p),
      error: (err) => console.error('Error updating product:', err),
    });
  }
}
