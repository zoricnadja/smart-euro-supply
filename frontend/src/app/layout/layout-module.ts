import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HomeComponent } from './home/home.component';
import { AppRoutingModule } from "../app-routing-module";
import { MaterialModule } from '../infrastructure/material/material-module';
import { NavBarComponent } from './nav-bar/nav-bar.component';

@NgModule({
  declarations: [
    HomeComponent,
    NavBarComponent,
  ],
  imports: [
    CommonModule,
    AppRoutingModule,
    MaterialModule
],
  exports: [
    NavBarComponent,
  ]
})
export class LayoutModule { }
