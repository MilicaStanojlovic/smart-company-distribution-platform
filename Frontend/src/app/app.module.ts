import { APP_INITIALIZER, NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HTTP_INTERCEPTORS, HttpClientModule, provideHttpClient, withFetch, withInterceptorsFromDi } from '@angular/common/http';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { CompanyModule } from './company/company.module';
import { LayoutModule } from './layout/layout.module';
import { BaseChartDirective, provideCharts, withDefaultRegisterables } from 'ng2-charts';
import { CommonModule } from '@angular/common'; // Za pajpove i ngFor/ngIf
import { FormsModule } from '@angular/forms'; // Za ngModel i forme
import { UserModule } from './user/user.module';
import { DashboardComponent } from './dashboard/dashboard.component';
import { JwtInterceptor } from '@auth0/angular-jwt';
import { I18nPluralPipe } from '@angular/common';
import { provideAnimationsAsync } from '@angular/platform-browser/animations/async';
import { Interceptor } from './auth/interceptor';
import { ErrorService } from './interceptors/error.service';
import { AuthService } from './auth/auth.service';
import {ProductModule} from "./product/product.module";
import { VehicleModule } from './vehicle/vehicle.module';
import { WarehouseModule } from './warehouse/warehouse.module';
import {ReactiveFormsModule} from "@angular/forms";
import {ManagersModule} from "./managers/managers.module";
import {FactoryModule} from "./factory/factory.module";
import { CreateOrderComponent } from './shop/create-order/create-order.component';
import { CustomerOrdersComponent } from './shop/customer-orders/customer-orders.component';

export function appInitializer(authService: AuthService) {
  return () => {
    const token = localStorage.getItem('currentAppUser');
    if (token) {
        return authService.fetchCurrentUser(); // Čeka da se završi pre pokretanja app
    }
    return Promise.resolve(null);
  };
}

@NgModule({
  declarations: [
    AppComponent,
    DashboardComponent,
    CreateOrderComponent,
    CustomerOrdersComponent
  ],
  imports: [
    BrowserModule,
    HttpClientModule,
    AppRoutingModule,
    UserModule,
    CompanyModule,
    LayoutModule,
    VehicleModule,
    BaseChartDirective, 
    ProductModule,
    WarehouseModule,
    ReactiveFormsModule,
    ManagersModule,
    FactoryModule,
    CommonModule, 
    FormsModule,
  ],
  providers: [
    provideAnimationsAsync(),
    I18nPluralPipe,
    {
      provide: HTTP_INTERCEPTORS,
      useClass: Interceptor,
      multi: true,
    },
    {
      provide: APP_INITIALIZER,
      useFactory: appInitializer,
      multi: true,
      deps: [AuthService]
    },
    { provide: HTTP_INTERCEPTORS, useClass: ErrorService, multi: true },
    provideHttpClient(withFetch(), withInterceptorsFromDi()),
    provideCharts(withDefaultRegisterables())
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
