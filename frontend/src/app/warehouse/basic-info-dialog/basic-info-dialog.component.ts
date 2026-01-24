import { AfterViewInit, ChangeDetectorRef, Component, computed, ElementRef, Inject, OnInit, signal, ViewChild } from '@angular/core';
import { FormGroup, FormBuilder, Validators, AbstractControl, FormArray, ReactiveFormsModule } from '@angular/forms';
import L from 'leaflet';
import { Country, City } from '../../models/address.model';
import { AddressService } from '../../services/address.service';
import { WarehouseService } from '../../services/warehouse.service';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { Warehouse, WarehouseBasicInfo } from '../../models/warehouse.model';
import { MaterialModule } from '../../infrastructure/material/material-module';
import { CommonModule } from '@angular/common';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-basic-info-dialog',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MaterialModule
  ],
  templateUrl: './basic-info-dialog.component.html',
})
export class BasicInfoDialogComponent implements OnInit, AfterViewInit {
  @ViewChild('mapContainer', { static: true }) mapContainer!: ElementRef<HTMLDivElement>;
  private map!: L.Map;
  private marker: L.Marker | null = null;

  countries: Country[] = [];
  cities: City[] = [];

  submitting = signal(false);
  submitError = signal<string | null>(null);
  submitSuccess = signal<boolean>(false);

  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private warehouseService: WarehouseService,
    private addressService: AddressService,
    public dialogRef: MatDialogRef<BasicInfoDialogComponent>,
    private cdr: ChangeDetectorRef,
    private snackBar: MatSnackBar,
    @Inject(MAT_DIALOG_DATA) public data: Warehouse,
  ) { }

  ngOnInit(): void {
    this.form = this.fb.group({
      name: [this.data?.name || '', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      address: [this.data?.address || '', [Validators.required, Validators.minLength(4), Validators.maxLength(200)]],
      countryId: [this.data?.country?.id || null, Validators.required],
      cityId: [this.data?.city?.id || null, Validators.required],
      latitude: [this.data?.latitude || null, Validators.required],
      longitude: [this.data?.longitude || null, Validators.required],
    });


    this.addressService.getCountries().subscribe({
      next: (data) => {
        this.countries = data;
        this.cdr.detectChanges();
      },
      error: () => console.error('Error loading countries'),
    });
  
    if (this.data?.country?.id) {
      this.addressService.getCities(this.data.country.id).subscribe({
        next: (data) => {
          this.cities = data;
          this.cdr.detectChanges();
        },
        error: () => console.error('Error loading cities'),
      });
    }

    this.form.get('countryId')!.valueChanges.subscribe((countryId) => {
      this.form.get('cityId')!.setValue(null);
      this.cities = [];
      if (countryId) {
        this.addressService.getCities(countryId).subscribe({
          next: (data) => {
            this.cities = data;
            this.cdr.detectChanges();
          },
          error: () => console.error('Error loading cities'),
        });
      }
    });
  }

  ngAfterViewInit(): void {
    const initialLat = this.data?.latitude || 44.0165;
    const initialLng = this.data?.longitude || 21.0059;
    const initialZoom = this.data?.latitude ? 12 : 7;

    this.map = L.map(this.mapContainer.nativeElement, {
      zoomControl: true,
      attributionControl: true
    }).setView([initialLat, initialLng], initialZoom);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    }).addTo(this.map);

    this.map.on('click', (e: L.LeafletMouseEvent) => {
      const { lat, lng } = e.latlng;
      this.setMarker(lat, lng);
      this.form.patchValue({ latitude: lat, longitude: lng });
      this.cdr.detectChanges();
    });

    if (this.data?.latitude && this.data?.longitude) {
      setTimeout(() => {
        this.setMarker(this.data.latitude, this.data.longitude);
      }, 100);
    }
  }

  private setMarker(lat: number, lng: number) {
    if (this.marker) {
      this.marker.setLatLng([lat, lng]);
    } else {
      this.marker = L.marker([lat, lng], {
        icon: L.icon({
          iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
          iconRetinaUrl:
            'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
          shadowUrl:
            'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
          iconSize: [25, 41],
          iconAnchor: [12, 41],
        }),
        draggable: true,
      }).addTo(this.map);

      this.marker.on('moveend', (ev: any) => {
        const { lat, lng } = ev.target.getLatLng();
        this.form.patchValue({ latitude: lat, longitude: lng });
        this.cdr.detectChanges();
      });
    }
  }

  onSubmit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    if (this.form.pristine && this.data.latitude == this.form.getRawValue().latitude){
      this.dialogRef.close();
      return;
    }
  
    const formValue = this.form.getRawValue();

    const warehouseData : WarehouseBasicInfo = {
      id: this.data.id,
      name: formValue.name,
      address: formValue.address,
      country: this.countries.find(country => country.id == formValue.countryId)!,
      city: this.cities.find(city => city.id == formValue.cityId)!,
      latitude: formValue.latitude,
      longitude: formValue.longitude,
    };

    this.warehouseService.updateWarehouse(warehouseData).subscribe({
        next: (warehouse) => {
          this.dialogRef.close(warehouse);
        },
        error: (error) => {
          console.error('Error updating warehouse:', error);
          this.snackBar.open("Error occured. Please try again later.")
        }
      });

  }

  onCancel(): void {
    this.dialogRef.close();
  }
}