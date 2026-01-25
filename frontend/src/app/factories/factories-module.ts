import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import {MaterialModule} from '../infrastructure/material/material-module';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {CreateFactoryComponent} from './create-factory/create-factory.component';
import {FactoryDetailsComponent} from './factory-details/factory-details.component';
import {FactoryListComponent} from './factory-list/factory-list.component';
import { FactoryBasicInfoDialogComponent } from './basic-info-dialog/factory-basic-info-dialog.component';



@NgModule({
  declarations: [
    CreateFactoryComponent,
    FactoryDetailsComponent,
    FactoryListComponent,
    FactoryBasicInfoDialogComponent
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
