import { Component, Inject, OnInit, signal } from '@angular/core';
import { FormGroup, FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { WarehouseService } from '../../services/warehouse.service';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { Sector } from '../../models/warehouse.model';
import { MaterialModule } from '../../infrastructure/material/material-module';
import { CommonModule } from '@angular/common';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-edit-sector-dialog',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MaterialModule
  ],
  templateUrl: './edit-sector-dialog.component.html',
})
export class EditSectorDialogComponent implements OnInit {

  editSectorForm!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private warehouseService: WarehouseService,
    public dialogRef: MatDialogRef<EditSectorDialogComponent>,
    private snackBar: MatSnackBar,
    @Inject(MAT_DIALOG_DATA) public data : {
      warehouseId: number,
      sector: Sector
    }
  ) { }

  ngOnInit(): void {
    this.editSectorForm = this.fb.group({
      name: [this.data.sector.name, [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      description: [this.data.sector.description, [Validators.required, Validators.minLength(4), Validators.maxLength(200)]],
      temperatureSetpoint: [this.data.sector.temperatureSetpoint, Validators.required],
    });
  }

  onSubmit() {
    if (this.editSectorForm.invalid) {
      this.editSectorForm.markAllAsTouched();
      return;
    }
  
    if (this.editSectorForm.pristine){
      this.dialogRef.close();
      return;
    }
    const formValue = this.editSectorForm.getRawValue();

    const sector : Sector = {
      id: this.data.sector.id,
      name: formValue.name,
      description: formValue.description,
      temperatureSetpoint: formValue.temperatureSetpoint,
    };
    console.log(sector)
    this.warehouseService.updateSector(sector, this.data.warehouseId).subscribe({
        next: (warehouse) => {
          this.dialogRef.close(warehouse);
        },
        error: (error) => {
          console.error('Error updating sector:', error);
          this.snackBar.open("Error occured. Please try again later.")._dismissAfter(1000)
          this.dialogRef.close();
        }
      });
  }

  onCancel(): void {
    this.dialogRef.close();
  }
}

