import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClientModule } from '@angular/common/http';
import { RegisterCompanyComponent } from './register-company/register-company.component';
import { CompanyRequestsComponent } from './company-requests/company-requests.component';
import { MyCompaniesComponent } from './my-companies/my-companies.component';
import { AppRoutingModule } from '../app-routing.module';
import { CompanyDetailsComponent } from './company-details/company-details.component';


@NgModule({
  declarations: [
    RegisterCompanyComponent,
    CompanyRequestsComponent,
    CompanyDetailsComponent,
    MyCompaniesComponent
  ],
  imports: [
    CommonModule,      
    FormsModule,  
    RouterModule,
    AppRoutingModule,     
    HttpClientModule,
  ],
  exports: [RegisterCompanyComponent]
})
export class CompanyModule { }
