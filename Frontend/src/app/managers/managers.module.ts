import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ManagersOverviewComponent } from './managers-overview/managers-overview.component';
import { RegisterModalComponent } from './register-modal/register-modal.component';
import {SharedModule} from "../shared/shared.module";
import {FormsModule} from "@angular/forms";


@NgModule({
  declarations: [
    ManagersOverviewComponent,
    RegisterModalComponent
  ],
  imports: [
    CommonModule,
    SharedModule,
    FormsModule
  ]
})
export class ManagersModule { }
