import { AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef, Component, ElementRef, Inject, ViewChild, inject } from '@angular/core';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import L from 'leaflet';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { City, Country } from '../../models/address.model';
import { Factory, FactoryBasicInfo } from '../../models/factory.model';
import { AddressService } from '../../services/address.service';
import { FactoryService } from '../../services/factory.service';
import {MaterialModule} from '../../infrastructure/material/material-module';

@Component({
  selector: 'app-factory-basic-info-dialog',
  templateUrl: './factory-basic-info-dialog.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    MaterialModule
  ]
})
export class FactoryBasicInfoDialogComponent implements AfterViewInit {
  private readonly fb = inject(FormBuilder);
  private readonly factoryService = inject(FactoryService);
  private readonly addressService = inject(AddressService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly snackBar = inject(MatSnackBar);

  @ViewChild('mapContainer', { static: true }) mapContainer!: ElementRef<HTMLDivElement>;
  private map!: L.Map;
  private marker: L.Marker | null = null;

  countries: Country[] = [];
  cities: City[] = [];

  form: FormGroup;

  constructor(
    public dialogRef: MatDialogRef<FactoryBasicInfoDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: Factory,
  ) {
    this.form = this.fb.group({
      name: [this.data?.name || '', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      address: [this.data?.address || '', [Validators.required, Validators.minLength(4), Validators.maxLength(200)]],
      countryId: [this.data?.country?.id || null, Validators.required],
      cityId: [this.data?.city?.id || null, Validators.required],
      latitude: [this.data?.latitude || null, Validators.required],
      longitude: [this.data?.longitude || null, Validators.required],
    });

    this.addressService.getCountries().subscribe({
      next: (countries) => {
        this.countries = countries;
        this.cdr.detectChanges();
      },
      error: () => console.error('Error loading countries'),
    });

    const initialCountryId = this.data?.country?.id;
    if (initialCountryId) {
      this.addressService.getCities(initialCountryId).subscribe({
        next: (cities) => {
          this.cities = cities;
          this.cdr.detectChanges();
        },
        error: () => console.error('Error loading cities'),
      });
    }

    this.form.get('countryId')!.valueChanges.subscribe((countryId: number | null) => {
      this.form.get('cityId')!.setValue(null);
      this.cities = [];
      if (!countryId) return;

      this.addressService.getCities(countryId).subscribe({
        next: (cities) => {
          this.cities = cities;
          this.cdr.detectChanges();
        },
        error: () => console.error('Error loading cities'),
      });
    });
  }

  ngAfterViewInit(): void {
    const initialLat = this.data?.latitude || 44.0165;
    const initialLng = this.data?.longitude || 21.0059;
    const initialZoom = this.data?.latitude ? 12 : 7;

    this.map = L.map(this.mapContainer.nativeElement, {
      zoomControl: true,
      attributionControl: true,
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
      setTimeout(() => this.setMarker(this.data.latitude, this.data.longitude), 100);
    }
  }

  private setMarker(lat: number, lng: number): void {
    if (this.marker) {
      this.marker.setLatLng([lat, lng]);
      return;
    }

    this.marker = L.marker([lat, lng], {
      icon: L.icon({
        iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
        iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
        shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
        iconSize: [25, 41],
        iconAnchor: [12, 41],
      }),
      draggable: true,
    }).addTo(this.map);

    this.marker.on('moveend', (ev: unknown) => {
      const target = ev as { target: L.Marker };
      const { lat, lng } = target.target.getLatLng();
      this.form.patchValue({ latitude: lat, longitude: lng });
      this.cdr.detectChanges();
    });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const v = this.form.getRawValue();
    const factoryData: FactoryBasicInfo = {
      id: this.data.id,
      name: v.name,
      address: v.address,
      country: this.countries.find((c) => c.id === v.countryId)!,
      city: this.cities.find((c) => c.id === v.cityId)!,
      latitude: v.latitude,
      longitude: v.longitude,
    };

    this.factoryService.updateFactory(factoryData).subscribe({
      next: (factory) => this.dialogRef.close(factory),
      error: (error) => {
        console.error('Error updating factory:', error);
        this.snackBar.open('Error occured. Please try again later.');
      },
    });
  }

  onCancel(): void {
    this.dialogRef.close();
  }
}

