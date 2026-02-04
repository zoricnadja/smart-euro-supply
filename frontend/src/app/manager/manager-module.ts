import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import {MaterialModule} from '../infrastructure/material/material-module';
import {ManagerListComponent} from './manager-list/manager-list.component';
import {RouterModule} from '@angular/router';



@NgModule({
  declarations: [
    ManagerListComponent
  ],
  imports: [
    CommonModule,
    RouterModule,
    MaterialModule
  ]
})
export class ManagerModule { }
