import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { Vehicle } from '../../models/vehicle.model';
import { VehicleService } from '../../services/vehicle.service';
import { ImageUploadDialogComponent } from '../../shared/image-upload-dialog/image-upload-dialog.component';
import { UpdateVehicleDialogComponent } from '../update-vehicle-dialog/update-vehicle-dialog.component';
import { MatSnackBar } from '@angular/material/snack-bar';
import { firstValueFrom } from 'rxjs';
import { ConfirmDialogComponent, ConfirmDialogData } from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { MaterialModule } from '../../infrastructure/material/material-module';

@Component({
  selector: 'app-vehicle-details',
  standalone: true,
  templateUrl: './vehicle-details.component.html',
  styleUrls: ['./vehicle-details.component.scss'],
  imports: [MaterialModule, ReactiveFormsModule, FormsModule, RouterLink]
})
export class VehicleDetailsComponent implements OnInit {
  vehicle: Vehicle | null = null;
  vehicleId = 0;

  constructor(
    private route: ActivatedRoute,
      public router: Router,
    private vehicleService: VehicleService,
    private cdr: ChangeDetectorRef,
    public dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.vehicleId = +params['id'];
      this.loadVehicle(this.vehicleId);
    });
  }

  private loadVehicle(id: number): void {
    this.vehicleService.getVehicleById(id).subscribe({
      next: (v) => {
        this.vehicle = v;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error fetching vehicle:', err)
    });
  }

  openImageDialog(): void {
    const dialogRef = this.dialog.open(ImageUploadDialogComponent, {
      width: '700px',
      panelClass: 'image-upload-dialog',
      data: {
        imageUrls: this.vehicle?.imageUrls || [],
        vehicleId: this.vehicle?.id
      }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (!result) return;
      const { newFiles = [], deletedUrls = [] } = result;
      if (newFiles.length === 0 && deletedUrls.length === 0) return;
      this.uploadImages(newFiles, deletedUrls);
    });
  }

  uploadImages(newFiles: File[], deletedUrls: string[]): void {
    const formData = new FormData();
    newFiles.forEach(f => formData.append('newImages', f));
    formData.append('imagesToDelete', new Blob([JSON.stringify(deletedUrls)], { type: 'application/json' }));

    this.vehicleService.updateVehicleImages(this.vehicleId, formData)
      .subscribe({
        next: (vehicle: Vehicle) => {
          this.vehicle = vehicle;
          this.cdr.detectChanges();
        },
        error: () => {
          console.error('Error updating vehicle images');
          this.snackBar.open('Error updating images. Please try again later.');
        }
      });
  }

  openEditDialog(): void {
    if (!this.vehicle) return;
    const dialogRef = this.dialog.open(UpdateVehicleDialogComponent, {
      width: '700px',
      data: this.vehicle,
      panelClass: 'basic-info-dialog'
    });

    dialogRef.afterClosed().subscribe(result => {
      if (!result) return;
      // result is the updated vehicle
      this.vehicle = result;
      this.cdr.detectChanges();
    });
  }

  async deleteVehicle(): Promise<void> {
    if (!this.vehicle?.id) return;
    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: 'Are you sure you want to delete vehicle - ' + this.vehicle.licensePlate + '? This action cannot be undone.',
      confirmText: 'Delete',
      cancelText: 'Cancel',
    };

    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      width: '420px',
      data,
      disableClose: true
    });

    const confirmed = await firstValueFrom(dialogRef.afterClosed());
    if (confirmed) {
      this.vehicleService.deleteVehicle(this.vehicle.id!).subscribe({
        next: () => this.router.navigate(['/vehicles']),
        error: (error) => console.error('Error deleting vehicle:', error),
        complete: () => {
          this.snackBar.open('Vehicle deleted successfully', 'Close', { duration: 3000 });
        }
      });
    } else {
      dialogRef.close();
    }
  }
}
