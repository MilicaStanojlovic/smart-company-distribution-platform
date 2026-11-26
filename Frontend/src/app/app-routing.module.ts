import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { RegisterComponent } from './user/register/register.component';
import { LoginComponent } from './user/login/login.component';
import { HomeComponent } from './user/home/home.component';
import { RegisterCompanyComponent } from './company/register-company/register-company.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { CompanyRequestsComponent } from './company/company-requests/company-requests.component';
import { AuthGuard } from './auth.guard';
import { MyCompaniesComponent } from './company/my-companies/my-companies.component';
import { CompanyDetailsComponent } from './company/company-details/company-details.component';
import { AddVehicleComponent } from './vehicle/add-vehicle/add-vehicle.component';
import { VehicleListComponent } from './vehicle/vehicle-list/vehicle-list.component';
import { VehicleDetailsComponent } from './vehicle/vehicle-details/vehicle-details.component';
import {ProductsOverviewComponent} from "./product/products-overview/products-overview.component";
import {CreateEditProductComponent} from "./product/create-edit-product/create-edit-product.component";
import { WarehouseDetailsComponent } from './warehouse/warehouse-details/warehouse-details.component';
import { WarehouseListComponent } from './warehouse/warehouse-list/warehouse-list.component';
import { WarehouseFormComponent } from './warehouse/warehouse-form/warehouse-form.component';
import {ManagersOverviewComponent} from "./managers/managers-overview/managers-overview.component";
import {CreateEditFactoryComponent} from "./factory/create-edit-factory/create-edit-factory.component";
import {FactoriesOverviewComponent} from "./factory/factories-overview/factories-overview.component";
import { CreateOrderComponent } from './shop/create-order/create-order.component';
import { CustomerOrdersComponent } from './shop/customer-orders/customer-orders.component';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'welcome', component: HomeComponent }, // JAVNA STRANICA (bez sidebara)
  
  // Kada se aplikacija upali (prazan path), idi na welcome
  { path: '', redirectTo: 'welcome', pathMatch: 'full' }, 

  // sa sidebarom
  { path: 'home-auth', component: HomeComponent, canActivate: [AuthGuard] }, 
  { path: 'register-company', component: RegisterCompanyComponent, canActivate: [AuthGuard],
    data: { role: ['CUSTOMER'] } 
  },
  { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard],
     data: { role: ['CUSTOMER', 'MANAGER', 'SUPER_MANAGER'] }
  },
  { path: 'manager/requests', component: CompanyRequestsComponent , canActivate: [AuthGuard],
     data: { role: ['MANAGER', 'SUPER_MANAGER'] }
  },
  { path: 'company-details/:id', component: CompanyDetailsComponent , canActivate: [AuthGuard],
     data: { role: ['MANAGER', 'CUSTOMER', 'SUPER_MANAGER'] }
  },
  { path: 'companies', component: MyCompaniesComponent , canActivate: [AuthGuard],
     data: { role: ['CUSTOMER'] } 
  },
  { path: 'register-company', component: RegisterCompanyComponent , canActivate: [AuthGuard],
     data: { role: ['CUSTOMER'] } 
  },
  { path: 'add-vehicle', component: AddVehicleComponent , canActivate: [AuthGuard],
     data: { role: ['MANAGER', 'SUPER_MANAGER'] }
  },
  { path: 'edit-vehicle/:id', component: AddVehicleComponent , canActivate: [AuthGuard],
     data: { role: ['MANAGER', 'SUPER_MANAGER'] }
  },
  { path: 'vehicles', component: VehicleListComponent , canActivate: [AuthGuard],
     data: { role: ['MANAGER', 'SUPER_MANAGER'] }
  },
  { path: 'vehicle-details/:id', component: VehicleDetailsComponent  , canActivate: [AuthGuard],
     data: { role: ['MANAGER', 'SUPER_MANAGER'] }
  },
  {
    path: 'products', component: ProductsOverviewComponent, canActivate: [AuthGuard],
    data: { role: ['MANAGER', 'SUPER_MANAGER']}
  },
  {
    path: 'products/new', component: CreateEditProductComponent, canActivate: [AuthGuard],
    data: { role: ['MANAGER', 'SUPER_MANAGER']}
  },
  {
    path: 'products/edit/:id', component: CreateEditProductComponent, canActivate: [AuthGuard],
    data: { role: ['MANAGER', 'SUPER_MANAGER'], mode: 'edit' }
  },
  {
    path: 'products/:id', component: CreateEditProductComponent, canActivate: [AuthGuard],
    data: { role: ['MANAGER', 'CUSTOMER', 'SUPER_MANAGER'], mode: 'view' }
  },

    {
        path: 'managers', component: ManagersOverviewComponent, canActivate: [AuthGuard],
        data: { role: ['SUPER_MANAGER'] }
    },

    {
        path: 'factories', component: FactoriesOverviewComponent, canActivate: [AuthGuard],
        data: { role: ['MANAGER', 'SUPER_MANAGER'] }
    },

    {
        path: 'factories/new', component: CreateEditFactoryComponent, canActivate: [AuthGuard],
        data: { role: ['MANAGER', 'SUPER_MANAGER'] }
    },

    {
        path: 'factories/edit/:id', component: CreateEditFactoryComponent, canActivate: [AuthGuard],
        data: { role: ['MANAGER', 'SUPER_MANAGER'], mode: 'edit' }
    },
    {
        path: 'factories/:id', component: CreateEditFactoryComponent, canActivate: [AuthGuard],
        data: { role: ['MANAGER', 'CUSTOMER', 'SUPER_MANAGER'], mode: 'view' }
    },
  { path: 'warehouses/:id', component: WarehouseDetailsComponent, canActivate: [AuthGuard], data: { role: ['MANAGER'] } },

  { path: 'warehouses', component: WarehouseListComponent , canActivate: [AuthGuard],
     data: { role: ['MANAGER', 'SUPER_MANAGER'] }
  },
  { path: 'warehouse-form', component: WarehouseFormComponent , canActivate: [AuthGuard],
     data: { role: ['MANAGER', 'SUPER_MANAGER'] }
  },
  { path: 'warehouse-form/:id', component: WarehouseFormComponent, canActivate: [AuthGuard],
     data: { role: ['MANAGER', 'SUPER_MANAGER'] }
   },
  { path: 'order', component: CreateOrderComponent , canActivate: [AuthGuard],
     data: { role: ['CUSTOMER'] } 
  },
  {
   path:'my-orders', component:CustomerOrdersComponent, canActivate: [AuthGuard],
   data: { role: ['CUSTOMER'] } 
  },
  { path: '**', redirectTo: 'welcome' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
