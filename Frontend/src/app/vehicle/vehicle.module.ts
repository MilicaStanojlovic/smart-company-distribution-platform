import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { VehicleListComponent } from './vehicle-list/vehicle-list.component';
import { AddVehicleComponent } from './add-vehicle/add-vehicle.component';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { AppRoutingModule } from '../app-routing.module';
import { VehicleDetailsComponent } from './vehicle-details/vehicle-details.component';
import { BaseChartDirective, provideCharts, withDefaultRegisterables } from 'ng2-charts';



@NgModule({
  declarations: [
    VehicleListComponent,
    AddVehicleComponent,
    VehicleDetailsComponent
  ],
  imports: [
    CommonModule,
    FormsModule,  
    RouterModule,
    AppRoutingModule,     
    HttpClientModule,
    BaseChartDirective
  ],
  providers: [
    provideCharts(withDefaultRegisterables())
  ]
})
export class VehicleModule { }
