import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './auth/login/login.component';
import { RegistrationComponent } from './auth/registration/registration.component';
import { HomeComponent } from './layout/home/home.component';
import { CreateWarehouseComponent } from './warehouse/create-warehouse/create-warehouse.component';
import { WarehousesComponent } from './warehouse/warehouses/warehouses.component';
import { WarehouseDetailsComponent } from './warehouse/warehouse-details/warehouse-details.component';

const routes: Routes = [
  {path: '', component : HomeComponent},
  {path: 'home', component : HomeComponent},
  {path: 'login', component : LoginComponent},
  {path: 'register', component : RegistrationComponent},
  { path: 'warehouses', children: [
    { path: '', component: WarehousesComponent },
    { path: 'create', component: CreateWarehouseComponent },
    // { path: ':id/update', component: UpdateWarehouseComponent },
    { path: ':id', component: WarehouseDetailsComponent }
  ]
  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
