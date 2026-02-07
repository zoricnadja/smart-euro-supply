import { NgModule, provideBrowserGlobalErrorListeners } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';

import { AppRoutingModule } from './app-routing-module';
import { AppComponent } from './app.component';
import { AuthModule } from './auth/auth-module';
import { MaterialModule } from './infrastructure/material/material-module';
import { HTTP_INTERCEPTORS, provideHttpClient, withFetch, withInterceptorsFromDi } from '@angular/common/http';
import { AuthInterceptor } from './interceptors/auth.interceptor';
import { SharedModule } from './shared/shared-module';
import { LayoutModule } from './layout/layout-module';
import { FactoriesModule } from './factories/factories-module';
import { WarehouseModuleModule } from './warehouse/warehouse-module';
import { ProductsModule } from './products/products-module';
import {VehicleModule} from './vehicle/vehicle-module';
import {CompanyModule} from './company/company-module';
import { OrdersModule } from './orders/orders-module';

@NgModule({
  declarations: [
    AppComponent,
  ],
  imports: [
    BrowserModule,
    AuthModule,
    MaterialModule,
    AppRoutingModule,
    LayoutModule,
    SharedModule,
    WarehouseModuleModule,
    FactoriesModule,
    ProductsModule,
    VehicleModule,
    AuthModule,
    CompanyModule,
    OrdersModule,
  ],
  providers: [
    provideBrowserGlobalErrorListeners(),
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    },
    provideHttpClient(withFetch(), withInterceptorsFromDi())
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
