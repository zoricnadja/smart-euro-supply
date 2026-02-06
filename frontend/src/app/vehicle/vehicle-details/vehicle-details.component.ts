import { Component, OnInit, ChangeDetectorRef, AfterViewInit, ViewChild, ElementRef } from '@angular/core';
import {ActivatedRoute, Router, RouterLink} from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import {Vehicle, VehicleLocation, VehicleStatus} from '../../models/vehicle.model';
import { VehicleService } from '../../services/vehicle.service';
import { ImageUploadDialogComponent } from '../../shared/image-upload-dialog/image-upload-dialog.component';
import { UpdateVehicleDialogComponent } from '../update-vehicle-dialog/update-vehicle-dialog.component';
import { MatSnackBar } from '@angular/material/snack-bar';
import { firstValueFrom } from 'rxjs';
import { ConfirmDialogComponent, ConfirmDialogData } from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { MaterialModule } from '../../infrastructure/material/material-module';
import * as L from 'leaflet';
import {SecureImagePipe} from '../../auth/secure-image-pipe';

@Component({
  selector: 'app-vehicle-details',
  standalone: true,
  templateUrl: './vehicle-details.component.html',
  styleUrls: ['./vehicle-details.component.scss'],
  imports: [MaterialModule, ReactiveFormsModule, FormsModule, RouterLink, SecureImagePipe],
})
export class VehicleDetailsComponent implements OnInit, AfterViewInit {
  @ViewChild('mapContainer', { static: false }) mapContainer!: ElementRef<HTMLDivElement>;
  private map!: L.Map | null;
  private marker: L.Marker | null = null;
  private mapInitAttempts = 0;

  vehicle: Vehicle | null = null;
  vehicleStatus: VehicleStatus | null = null;
  vehicleLocation: VehicleLocation | null = null;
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

  ngAfterViewInit(): void {
    // try to initialize map now if container is present (if vehicle block was rendered)
    setTimeout(() => this.ensureMapInitialized(), 50);
  }

  onWindowResize(_ev: Event) {
    try { this.map?.invalidateSize(); } catch (e) { /* ignore */ }
  }

  private ensureMapInitialized(): void {
    if (this.map) return;

    if (!this.mapContainer || !this.mapContainer.nativeElement) {
      this.mapInitAttempts++;
      if (this.mapInitAttempts <= 10) {
        setTimeout(() => this.ensureMapInitialized(), 200);
      }
      return;
    }

    this.map = L.map(this.mapContainer.nativeElement, {
      zoomControl: true,
      attributionControl: true
    }).setView([44.0165, 21.0059], 7);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    }).addTo(this.map);

    try {
      this.map.whenReady(() => { try { this.map?.invalidateSize(); } catch(e){} });
    } catch (e) {  }

    if (this.vehicleLocation && this.vehicleLocation.latitude != null && this.vehicleLocation.longitude != null) {
      this.setMarker(this.vehicleLocation.latitude, this.vehicleLocation.longitude);
      this.map.setView([this.vehicleLocation.latitude, this.vehicleLocation.longitude], 12);
      setTimeout(() => { try { this.map?.invalidateSize(); } catch(e){} }, 300);
    }
  }

  private loadVehicle(id: number): void {
    this.vehicleService.getVehicleById(id).subscribe({
      next: (v) => {
        this.vehicle = v;
        this.cdr.detectChanges();
        if(v.statusId)
          this.loadVehicleStatus(v.statusId);
        if(v.locationId)
          this.loadVehicleLocation(v.locationId);
      },
      error: (err) => console.error('Error fetching vehicle:', err)
    });
  }

  private loadVehicleStatus(id: number): void {
    this.vehicleService.getVehicleStatusById(id).subscribe({
      next: (v) => {
        this.vehicleStatus = v;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error fetching vehicle status:', err)
    });
  }

  private loadVehicleLocation(id: number): void {
    this.vehicleService.getVehicleLocationById(id).subscribe({
      next: (v) => {
        this.vehicleLocation = v;
        this.cdr.detectChanges();
        setTimeout(() => this.ensureMapInitialized(), 50);
        // set marker if map is initialized
        if (this.map && this.vehicleLocation && this.vehicleLocation.latitude != null && this.vehicleLocation.longitude != null) {
          this.setMarker(this.vehicleLocation.latitude, this.vehicleLocation.longitude);
          this.map.setView([this.vehicleLocation.latitude, this.vehicleLocation.longitude], 12);
          setTimeout(() => { try { this.map?.invalidateSize(); } catch(e){} }, 300);
        }
      },
      error: (err) => console.error('Error fetching vehicle location:', err)
    });
  }

  private setMarker(lat: number, lng: number) {
    if (!this.map) return;

    if (this.marker) {
      this.marker.setLatLng([lat, lng]);
    } else {
      this.marker = L.marker([lat, lng], {
        icon: L.icon({
          iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
          iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
          shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
          iconSize: [25, 41],
          iconAnchor: [12, 41],
        }),
        draggable: false,
      }).addTo(this.map);
    }
    // ensure layout fix after marker change
    setTimeout(() => { try { this.map?.invalidateSize(); } catch(e){} }, 200);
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
      result.imageUrls = this.vehicle!.imageUrls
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
