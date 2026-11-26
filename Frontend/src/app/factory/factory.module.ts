import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CreateEditFactoryComponent } from './create-edit-factory/create-edit-factory.component';
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import { FactoriesOverviewComponent } from './factories-overview/factories-overview.component';
import {ProductModule} from "../product/product.module";



@NgModule({
  declarations: [
    CreateEditFactoryComponent,
    FactoriesOverviewComponent
  ],
    imports: [
        CommonModule,
        FormsModule,
        ReactiveFormsModule,
        ProductModule
    ]
})
export class FactoryModule { }
