import {
  ChangeDetectionStrategy,
  Component,
  inject,
  signal,
} from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { Category } from '../../models/product.model';
import { Factory } from '../../models/factory.model';
import { CategoryService } from '../../services/category.service';
import { FactoryService } from '../../services/factory.service';
import { ProductService } from '../../services/product.service';

type ImagePreview = { file: File; url: string };

@Component({
  selector: 'app-create-product',
  standalone: false,
  templateUrl: './create-product.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CreateProductComponent {
  private readonly fb = inject(FormBuilder);
  private readonly productService = inject(ProductService);
  private readonly categoryService = inject(CategoryService);
  private readonly factoryService = inject(FactoryService);
  private readonly router = inject(Router);

  submitting = signal(false);
  noImages = signal(false);
  submitError = signal<string | null>(null);

  categories = signal<Category[]>([]);
  factories = signal<Factory[]>([]);

  // creatingCategory = signal(false);
  // categoryCreateError = signal<string | null>(null);

  imagePreview = signal<ImagePreview | null>(null);
  readonly MAX_IMAGE_MB = 5;
  readonly ACCEPTED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'];

  form: FormGroup = this.fb.group({
    type: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
    description: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(500)]],
    categoryId: [null as number | null, [Validators.required]],
    // newCategoryType: [''],
    factoryIds: [[] as number[], [Validators.required]],
    quantity: [0, [Validators.required, Validators.min(0)]],
    price: [0, [Validators.required, Validators.min(0)]],
    weight: [0, [Validators.required, Validators.min(0)]],
    isAvailable: [true, [Validators.required]],
  });

  constructor() {
    this.loadCategories();
    this.loadFactories();
  }

  private loadCategories(): void {
    this.categoryService.getCategories().subscribe({
      next: (cats) => this.categories.set(cats),
      error: (e) => console.error('Error loading categories:', e),
    });
  }

  private loadFactories(): void {
    this.factoryService.getFactories(0, 100).subscribe({
      next: (f) => this.factories.set(f.content),
      error: (e) => console.error('Error loading factories:', e),
    });
  }

  // createCategoryInline(): void {
  //   const type = String(this.form.get('newCategoryType')?.value ?? '').trim();
  //   if (!type) return;
  //
  //   this.creatingCategory.set(true);
  //   this.categoryCreateError.set(null);
  //
  //   this.categoryService.createCategory(type).subscribe({
  //     next: (created) => {
  //       this.categories.set([...this.categories(), created]);
  //       this.form.patchValue({ categoryId: created.id, newCategoryType: '' });
  //       this.creatingCategory.set(false);
  //     },
  //     error: (err) => {
  //       this.creatingCategory.set(false);
  //       this.categoryCreateError.set(err?.error?.error || 'Error creating category.');
  //     },
  //   });
  // }

  onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    if (!this.ACCEPTED_IMAGE_TYPES.includes(file.type)) {
      input.value = '';
      return;
    }

    const sizeMb = file.size / (1024 * 1024);
    if (sizeMb > this.MAX_IMAGE_MB) {
      input.value = '';
      return;
    }

    const reader = new FileReader();
    reader.onload = () => this.imagePreview.set({ file, url: reader.result as string });
    reader.onerror = () => this.imagePreview.set(null);
    reader.readAsDataURL(file);

    input.value = '';
  }

  removeImage(): void {
    this.imagePreview.set(null);
  }

  cancel(): void {
    this.router.navigate(['/products']);
  }

  submit(): void {
    this.noImages.set(this.imagePreview() === null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    if (this.imagePreview() === null) return;

    this.submitting.set(true);
    this.submitError.set(null);

    const v = this.form.getRawValue();

    const productData = {
      type: v.type,
      description: v.description,
      quantity: Number(v.quantity),
      price: Number(v.price),
      weight: Number(v.weight),
      isAvailable: !!v.isAvailable,
      categoryId: v.categoryId,
      factoryIds: v.factoryIds,
    };

    const fd = new FormData();
    fd.append('data', new Blob([JSON.stringify(productData)], { type: 'application/json' }));
    fd.append('image', this.imagePreview()!.file);

    this.productService.createProduct(fd).subscribe({
      next: () => {
        this.submitting.set(false);
        this.router.navigate(['/products']);
      },
      error: (err) => {
        this.submitting.set(false);
        this.submitError.set(err?.error?.error || 'An error occurred.');
      },
    });
  }
}
