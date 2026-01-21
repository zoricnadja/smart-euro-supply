import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MaterialModule } from '../infrastructure/material/material-module';
import { ReactiveFormsModule } from '@angular/forms';
import { CreateWarehouseComponent } from './create-warehouse/create-warehouse.component';
import { WarehousesComponent } from './warehouses/warehouses.component';

@NgModule({
  declarations: [
    CreateWarehouseComponent,
    WarehousesComponent,
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MaterialModule,
  ]
})
export class WarehouseModuleModule { }
