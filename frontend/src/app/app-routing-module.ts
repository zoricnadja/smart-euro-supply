import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './auth/login/login.component';
import { RegistrationComponent } from './auth/registration/registration.component';
import { HomeComponent } from './layout/home/home.component';
import { CreateWarehouseComponent } from './warehouse/create-warehouse/create-warehouse.component';
import {CreateVehicleComponent} from './vehicle/create-vehicle/create-vehicle.component';
import {CreateCompanyComponent} from './company/create-company/create-company.component';

const routes: Routes = [
  {path: '', component : HomeComponent},
  {path: 'home', component : HomeComponent},
  {path: 'login', component : LoginComponent},
  {path: 'register', component : RegistrationComponent},
  {path: 'create-warehouse',component: CreateWarehouseComponent},
  {path:'create-vehicle',component : CreateVehicleComponent},
  {path: 'create-company', component : CreateCompanyComponent}
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
