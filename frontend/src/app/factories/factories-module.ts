import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import {MaterialModule} from '../infrastructure/material/material-module';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {FactoryDetailsComponent} from './factory-details/factory-details.component';
import {FactoryListComponent} from './factory-list/factory-list.component';
import {FactoryProductionStatsComponent} from './production-stats/factory-production-stats.component';


@NgModule({
  declarations: [
    FactoryDetailsComponent,
    FactoryListComponent,
    FactoryProductionStatsComponent,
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
