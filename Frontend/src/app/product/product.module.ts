import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ProductsOverviewComponent } from './products-overview/products-overview.component';
import {FormsModule} from "@angular/forms";
import { CreateEditProductComponent } from './create-edit-product/create-edit-product.component';
import {MatSnackBarModule} from "@angular/material/snack-bar";
import {SharedModule} from "../shared/shared.module";
import {RouterLink} from "@angular/router";



@NgModule({
    declarations: [
        ProductsOverviewComponent,
        CreateEditProductComponent
    ],
    exports: [
        ProductsOverviewComponent
    ],
    imports: [
        CommonModule,
        FormsModule,
        MatSnackBarModule,
        SharedModule,
        RouterLink
    ]
})
export class ProductModule { }
