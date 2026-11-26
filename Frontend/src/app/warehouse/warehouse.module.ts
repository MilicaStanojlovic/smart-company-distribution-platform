import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { WarehouseListComponent } from './warehouse-list/warehouse-list.component';
import { WarehouseFormComponent } from './warehouse-form/warehouse-form.component';
import { WarehouseDetailsComponent } from './warehouse-details/warehouse-details.component';
import { FormsModule } from '@angular/forms';
import { BaseChartDirective } from 'ng2-charts';
import { RouterModule } from '@angular/router';
import { AppRoutingModule } from '../app-routing.module';

@NgModule({
  declarations: [
    WarehouseListComponent,
    WarehouseFormComponent,
    WarehouseDetailsComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    BaseChartDirective,
    AppRoutingModule,
    RouterModule
    
  ]
})
export class WarehouseModule { }
