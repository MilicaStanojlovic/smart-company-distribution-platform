import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ConfirmDialogComponent } from './confirm-dialog/confirm-dialog.component';
import {MatDialogActions, MatDialogContent, MatDialogModule} from "@angular/material/dialog";
import {MatButtonModule} from "@angular/material/button";
import { RegistrationFormComponent } from './registration-form/registration-form.component';
import {ReactiveFormsModule} from "@angular/forms";



@NgModule({
  declarations: [
    ConfirmDialogComponent,
    RegistrationFormComponent
  ],
  exports: [
      RegistrationFormComponent
  ],
  imports: [
    CommonModule,
    MatDialogModule,
    MatButtonModule,
    ReactiveFormsModule
  ]
})
export class SharedModule { }
