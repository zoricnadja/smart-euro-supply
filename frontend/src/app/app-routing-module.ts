import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './auth/login/login.component';
import { RegistrationComponent } from './auth/registration/registration.component';
import { HomeComponent } from './layout/home/home.component';
import { CreateWarehouseComponent } from './warehouse/create-warehouse/create-warehouse.component';
import {CreateVehicleComponent} from './vehicle/create-vehicle/create-vehicle.component';
import {CreateCompanyComponent} from './company/create-company/create-company.component';
import { WarehousesComponent } from './warehouse/warehouses/warehouses.component';
import { WarehouseDetailsComponent } from './warehouse/warehouse-details/warehouse-details.component';
import { AuthGuard } from './auth/auth.guard';
import { RoleGuard } from './auth/role.guard';
import { StatusGuard } from './auth/status.guard';
import { ForbiddenComponent } from './shared/forbidden/forbidden.component';
import { VehiclesComponent } from './vehicle/vehicles/vehicles.component';
import { VehicleDetailsComponent } from './vehicle/vehicle-details/vehicle-details.component';
import { CompaniesComponent } from './company/companies/companies.component';
import { CompanyDetailsComponent } from './company/company-details/company-details.component';
import {FactoryListComponent} from './factories/factory-list/factory-list.component';
import {CreateFactoryComponent} from './factories/create-factory/create-factory.component';
import {FactoryDetailsComponent} from './factories/factory-details/factory-details.component';
import { ProductListComponent } from './products/product-list/product-list.component';
import { CreateProductComponent } from './products/create-product/create-product.component';
import { ProductDetailsComponent } from './products/product-details/product-details.component';
import {DistanceStatsComponent} from './vehicle/distance-stats/distance-stats.component';
import { TemperatureStatsComponent } from './warehouse/temperature-stats/temperature-stats.component';
import { ManagerListComponent } from './manager/manager-list/manager-list.component';
import { ChangePasswordComponent } from './auth/change-password/change-password.component';
import { CreateOrderComponent } from './orders/create-order/create-order.component';
import { MyOrdersComponent } from './orders/my-orders/my-orders.component';
import { FactoryProductionStatsComponent } from './factories/production-stats/factory-production-stats.component';

const routes: Routes = [
  {path: '', component : HomeComponent},
  {path: 'home', component : HomeComponent},
  {path: 'login', component : LoginComponent},
  {path: 'register', component : RegistrationComponent},
  { path: 'change-password', component: ChangePasswordComponent, canActivate: [AuthGuard] },
  { path: 'warehouses', children: [
    { path: '', component: WarehousesComponent },
    { path: 'new', component: CreateWarehouseComponent },
    { path: ':id', component: WarehouseDetailsComponent },
  ], canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER']}},
  { path: 'warehouses/:id/sectors/:sectorId/temperature-stats', component: TemperatureStatsComponent,
    canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER']}
  },

  { path: 'companies', children: [
    { path: '', component: CompaniesComponent },
    {path: 'new', component : CreateCompanyComponent, canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['BUYER'] }},
    { path: ':id', component: CompanyDetailsComponent },
  ], canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER', 'BUYER'] }},
  { path: 'factories', children: [
    { path: '', component: FactoryListComponent },
    { path: 'new', component : CreateFactoryComponent, canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER'] }},
    { path: ':id', component: FactoryDetailsComponent },
  ], canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER'] } },
  { path: 'factories/:id/products/:productId/production-stats', component: FactoryProductionStatsComponent,
    canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER'] }
  },
  { path: 'products', children: [
      { path: '', component: ProductListComponent },
      { path: 'new', component: CreateProductComponent, canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER'] } },
    ], canActivate: [AuthGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER'] } },
  { path: 'products/:id', component: ProductDetailsComponent, canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['BUYER', 'MANAGER', 'SUPER_MANAGER'] } },
  { path: 'orders', children: [
    { path: '', component: MyOrdersComponent },
    { path: 'new', component: CreateOrderComponent },
  ], canActivate: [AuthGuard, RoleGuard], data: { roles: ['BUYER'] } },
  { path: 'forbidden', component: ForbiddenComponent},
  {path:'create-vehicle',component : CreateVehicleComponent},
  { path: 'vehicles', children: [
    { path: '', component: VehiclesComponent },
    { path: ':id', component: VehicleDetailsComponent},
  ], canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER'] }},
  {path: 'vehicles/:id/distance-stats', component: DistanceStatsComponent, canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER', 'MANAGER'] }},
  { path: 'managers', children: [
    { path: '', component: ManagerListComponent },
    { path: 'new', component: RegistrationComponent, data: { registerRole: 'MANAGER' } },
  ], canActivate: [AuthGuard, StatusGuard, RoleGuard], data: { roles: ['SUPER_MANAGER'] } },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
