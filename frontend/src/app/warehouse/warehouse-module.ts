import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MaterialModule } from '../infrastructure/material/material-module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CreateWarehouseComponent } from './create-warehouse/create-warehouse.component';
import { WarehousesComponent } from './warehouses/warehouses.component';
import { WarehouseDetailsComponent } from './warehouse-details/warehouse-details.component';
import { BrowserModule } from '@angular/platform-browser';
import { EditSectorDialogComponent } from './edit-sector-dialog/edit-sector-dialog.component';

@NgModule({
  declarations: [
    CreateWarehouseComponent,
    WarehousesComponent,
    WarehouseDetailsComponent,
    EditSectorDialogComponent,
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MaterialModule,
    FormsModule,
    BrowserModule
  ]
})
export class WarehouseModuleModule { }
