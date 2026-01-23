import { ChangeDetectorRef, Component, Inject, OnInit, signal } from '@angular/core';
import { FormGroup, FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { AddressService } from '../../services/address.service';
import { WarehouseService } from '../../services/warehouse.service';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { Sector } from '../../models/warehouse.model';
import { MaterialModule } from '../../infrastructure/material/material-module';
import { CommonModule } from '@angular/common';
import { MatSnackBar } from '@angular/material/snack-bar';
@Component({
  selector: 'app-create-sector-dialog',
    standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MaterialModule
  ],
  templateUrl: './create-sector-dialog.component.html',
})
export class CreateSectorDialogComponent implements OnInit {
  submitting = signal(false);
  submitError = signal<string | null>(null);
  submitSuccess = signal<boolean>(false);

  addSectorForm!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private warehouseService: WarehouseService,
    private addressService: AddressService,
    public dialogRef: MatDialogRef<CreateSectorDialogComponent>,
    private cdr: ChangeDetectorRef,
    private snackBar: MatSnackBar,
    @Inject(MAT_DIALOG_DATA) public warehouseId: number,
  ) { }

  ngOnInit(): void {
    this.addSectorForm = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      description: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(200)]],
      temperatureSetpoint: [ null as number | null, Validators.required],
    });
  }

  onSubmit() {
    if (this.addSectorForm.invalid) {
      this.addSectorForm.markAllAsTouched();
      return;
    }
  
    const formValue = this.addSectorForm.getRawValue();

    const sector : Sector = {
      name: formValue.name,
      description: formValue.description,
      temperatureSetpoint: formValue.temperatureSetpoint,
    };

    this.warehouseService.addSector(sector, this.warehouseId).subscribe({
        next: (warehouse) => {
          this.dialogRef.close(warehouse);
        },
        error: (error) => {
          console.error('Error creating sector:', error);
          this.snackBar.open("Error occured. Please try again later.")._dismissAfter(10)
        }
      });
  }

  onCancel(): void {
    this.dialogRef.close();
  }
}
