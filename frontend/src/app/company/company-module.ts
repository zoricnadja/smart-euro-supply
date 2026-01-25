import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CreateCompanyComponent } from './create-company/create-company.component';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatOptionModule } from '@angular/material/core';
import {ReactiveFormsModule} from '@angular/forms';



@NgModule({
  declarations: [
    CreateCompanyComponent
  ],
    imports: [
      CommonModule,
      ReactiveFormsModule,
      MatFormFieldModule,
      MatIconModule,
      MatButtonModule,
      MatProgressSpinnerModule,
      MatInputModule,
      MatSelectModule,
      MatOptionModule,
    ]
})
export class CompanyModule { }
