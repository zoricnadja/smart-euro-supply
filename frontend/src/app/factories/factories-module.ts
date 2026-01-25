import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import {MaterialModule} from '../infrastructure/material/material-module';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {CreateFactoryComponent} from './create-factory/create-factory.component';
import {FactoryListComponent} from './factory-list/factory-list.component';



@NgModule({
  declarations: [
    CreateFactoryComponent,
    FactoryListComponent
  ],
  imports: [
    CommonModule,
    MaterialModule,
    FormsModule,
    ReactiveFormsModule,
    RouterLink
  ]
})
export class FactoriesModule { }
