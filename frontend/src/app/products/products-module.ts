import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { MaterialModule } from '../infrastructure/material/material-module';

import { ProductListComponent } from './product-list/product-list.component';
import { CreateProductComponent } from './create-product/create-product.component';
import { ProductDetailsComponent } from './product-details/product-details.component';
import { ProductBasicInfoDialogComponent } from './product-basic-info-dialog/product-basic-info-dialog.component';

@NgModule({
  declarations: [
    ProductListComponent,
    CreateProductComponent,
    ProductDetailsComponent,
    ProductBasicInfoDialogComponent,
  ],
  imports: [CommonModule, MaterialModule, FormsModule, ReactiveFormsModule, RouterLink],
})
export class ProductsModule {}
