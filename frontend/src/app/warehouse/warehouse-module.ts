import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MaterialModule } from '../infrastructure/material/material-module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { CreateWarehouseComponent } from './create-warehouse/create-warehouse.component';
import { WarehouseDetailsComponent } from './warehouse-details/warehouse-details.component';
import { BrowserModule } from '@angular/platform-browser';
import { RouterModule } from '@angular/router';

@NgModule({
  declarations: [
    CreateWarehouseComponent,
  ],
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MaterialModule,
    FormsModule,
    RouterModule,
    BrowserModule
  ]
})
export class WarehouseModuleModule { }