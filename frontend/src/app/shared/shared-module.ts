import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ConfirmDialogComponent } from './confirm-dialog.component/confirm-dialog.component';
import { MaterialModule } from '../infrastructure/material/material-module';
import { ImageUploadDialogComponent } from './image-upload-dialog/image-upload-dialog.component';
import { ReactiveFormsModule } from '@angular/forms';

@NgModule({
  declarations: [
    ConfirmDialogComponent,
    ImageUploadDialogComponent
  ],
  imports: [
    CommonModule,
    MaterialModule,
    ReactiveFormsModule
  ]
})
export class SharedModule { }
