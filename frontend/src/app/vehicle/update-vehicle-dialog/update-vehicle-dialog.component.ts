import { Component, OnInit, ChangeDetectorRef, Inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { CommonModule } from '@angular/common';
import { MaterialModule } from '../../infrastructure/material/material-module';
import { Vehicle, VehicleBrand, VehicleModel } from '../../models/vehicle.model';
import { VehicleService } from '../../services/vehicle.service';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-update-vehicle-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MaterialModule],
  templateUrl: './update-vehicle-dialog.component.html',
  styleUrls: ['./update-vehicle-dialog.component.scss']
})
export class UpdateVehicleDialogComponent implements OnInit {
  form!: FormGroup;
  vehicle!: Vehicle;
  vehicleBrands: VehicleBrand[] = [];
  vehicleModels: VehicleModel[] = [];
  submitting = false;

  constructor(
    private fb: FormBuilder,
    private vehicleService: VehicleService,
    private cdr: ChangeDetectorRef,
    private snackBar: MatSnackBar,
    public dialogRef: MatDialogRef<UpdateVehicleDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: Vehicle
  ) {
    this.vehicle = data;
  }

  ngOnInit(): void {
    this.form = this.fb.group({
      licensePlate: [this.vehicle?.licensePlate || '', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      weightLimit: [this.vehicle?.weightLimit || null, Validators.required],
      brandId: [this.vehicle?.brandId || null, Validators.required],
      modelId: [this.vehicle?.modelId || null, Validators.required],
    });

    this.loadBrands();

    this.form.get('brandId')!.valueChanges.subscribe((brandId) => {
      this.form.get('modelId')!.reset();
      this.vehicleModels = [];
      if (brandId) this.loadModels(brandId);
    });

    if (this.vehicle?.brandId) {
      this.loadModels(this.vehicle.brandId);
    }
  }

  private loadBrands() {
    this.vehicleService.getVehicleBrands().subscribe({ next: (d) => { this.vehicleBrands = d; this.cdr.detectChanges(); }, error: () => console.error('Error loading brands') });
  }

  private loadModels(brandId: number) {
    this.vehicleService.getVehicleModels(brandId).subscribe({ next: (d) => { this.vehicleModels = d; this.cdr.detectChanges(); }, error: () => console.error('Error loading models') });
  }

  submit() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const v = this.form.getRawValue();
    const updated: Vehicle = {
      id: this.vehicle.id,
      licensePlate: v.licensePlate,
      weightLimit: v.weightLimit,
      modelId: v.modelId,
      modelName: this.vehicleModels.find(m => m.id === v.modelId)?.name || this.vehicle.modelName || '',
      brandId: v.brandId,
      brandName: this.vehicleBrands.find(b => b.id === v.brandId)?.name || this.vehicle.brandName || '',
      imageUrls: this.vehicle.imageUrls || []
    };

    this.submitting = true;
    this.vehicleService.updateVehicle(updated, this.vehicle.id).subscribe({
      next: (veh) => {
        this.submitting = false;
        this.snackBar.open('Vehicle updated successfully', 'Close', { duration: 3000 });
        this.dialogRef.close(veh);
      },
      error: (err) => {
        this.submitting = false;
        console.error('Error updating vehicle', err);
        this.snackBar.open('Error updating vehicle. Please try again later.');
      }
    });
  }

  cancel() {
    this.dialogRef.close();
  }
}
