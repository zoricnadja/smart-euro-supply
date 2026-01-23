import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ConfirmDialogComponent } from './confirm-dialog.component/confirm-dialog.component';
import { MaterialModule } from '../infrastructure/material/material-module';
import { ReactiveFormsModule } from '@angular/forms';
import { ImageUploadDialogComponent } from './image-upload-dialog/image-upload-dialog.component';
import { ForbiddenComponent } from './forbidden/forbidden.component';
import { RouterModule } from '@angular/router';

@NgModule({
  declarations: [
    ConfirmDialogComponent,
    ImageUploadDialogComponent,
    ForbiddenComponent
  ],
  imports: [
    CommonModule,
    MaterialModule,
    ReactiveFormsModule,
    RouterModule
  ]
})
export class SharedModule { }
