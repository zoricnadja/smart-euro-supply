import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MaterialModule } from '../infrastructure/material/material-module';
import { ReactiveFormsModule } from '@angular/forms';
import { CreateWarehouseComponent } from './create-warehouse/create-warehouse.component';

@NgModule({
  declarations: [
    CreateWarehouseComponent,
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MaterialModule,
  ]
})
export class WarehouseModuleModule { }
