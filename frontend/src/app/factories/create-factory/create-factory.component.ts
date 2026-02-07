import {
  AfterViewInit,
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  ViewChild,
  computed,
  inject,
  signal,
} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import * as L from 'leaflet';
import { Router } from '@angular/router';
import { AddressService } from '../../services/address.service';
import { FactoryService } from '../../services/factory.service';
import { City, Country } from '../../models/address.model';
import {MaterialModule} from '../../infrastructure/material/material-module';

type ImagePreview = { file: File; url: string };

@Component({
  selector: 'app-create-factory',
  templateUrl: './create-factory.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    ReactiveFormsModule,
    MaterialModule
  ]
})
export class CreateFactoryComponent implements AfterViewInit {
  private readonly fb = inject(FormBuilder);
  private readonly factoryService = inject(FactoryService);
  private readonly addressService = inject(AddressService);
  private readonly router = inject(Router);

  @ViewChild('mapContainer', { static: true }) mapContainer!: ElementRef<HTMLDivElement>;
  private map!: L.Map;
  private marker: L.Marker | null = null;

  countries = signal<Country[]>([]);
  cities = signal<City[]>([]);

  submitting = signal(false);
  noImages = signal(false);
  submitError = signal<string | null>(null);
  submitSuccess = signal(false);
  imagePreviews = signal<ImagePreview[]>([]);

  readonly MAX_IMAGES = 8;
  readonly MAX_IMAGE_MB = 5;
  readonly ACCEPTED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'];

  imagesCount = computed(() => this.imagePreviews().length);

  form: FormGroup = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
    address: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(200)]],
    countryId: [null as number | null, Validators.required],
    cityId: [null as number | null, Validators.required],
    latitude: [null as number | null, Validators.required],
    longitude: [null as number | null, Validators.required],
  });

  constructor() {
    this.loadCountries();

    this.form.get('countryId')!.valueChanges.subscribe((countryId) => {
      this.form.get('cityId')!.reset();
      this.cities.set([]);
      if (countryId) this.loadCities(countryId);
    });
  }

  ngAfterViewInit(): void {
    this.map = L.map(this.mapContainer.nativeElement, {
      zoomControl: true,
      attributionControl: true,
    }).setView([44.0165, 21.0059], 7);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    }).addTo(this.map);

    this.map.on('click', (e: L.LeafletMouseEvent) => {
      const { lat, lng } = e.latlng;
      this.setMarker(lat, lng);
      this.form.patchValue({ latitude: lat, longitude: lng });
    });

    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition((pos) => {
        const lat = pos.coords.latitude;
        const lng = pos.coords.longitude;
        this.map.setView([lat, lng], 12);
      });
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
    });
  }

  private loadCountries(): void {
    this.addressService.getCountries().subscribe({
      next: (data) => this.countries.set(data),
      error: () => console.error('Error loading countries'),
    });
  }

  private loadCities(countryId: number): void {
    this.addressService.getCities(countryId).subscribe({
      next: (data) => this.cities.set(data),
      error: () => console.error('Error loading cities'),
    });
  }

  onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const files = input.files;
    if (!files || files.length === 0) return;

    const current = this.imagePreviews();
    const availableSlots = this.MAX_IMAGES - current.length;
    if (availableSlots <= 0) return;

    const filesToProcess = Math.min(files.length, availableSlots);
    const validFiles: File[] = [];

    for (let i = 0; i < filesToProcess; i++) {
      const file = files[i];

      if (!this.ACCEPTED_IMAGE_TYPES.includes(file.type)) continue;
      const sizeMb = file.size / (1024 * 1024);
      if (sizeMb > this.MAX_IMAGE_MB) continue;

      validFiles.push(file);
    }

    if (validFiles.length === 0) return;

    const newPreviews: ImagePreview[] = [];
    let processed = 0;

    validFiles.forEach((file) => {
      const reader = new FileReader();
      reader.onload = () => {
        newPreviews.push({ file, url: reader.result as string });
        processed++;
        if (processed === validFiles.length) this.imagePreviews.set([...current, ...newPreviews]);
      };
      reader.onerror = () => {
        processed++;
        if (processed === validFiles.length && newPreviews.length > 0) {
          this.imagePreviews.set([...current, ...newPreviews]);
        }
      };
      reader.readAsDataURL(file);
    });

    input.value = '';
  }

  removeImage(index: number): void {
    const imgs = [...this.imagePreviews()];
    imgs.splice(index, 1);
    this.imagePreviews.set(imgs);
  }

  cancel(): void {
    this.router.navigate(['/factories']);
  }

  submit(): void {
    this.noImages.set(this.imagePreviews().length === 0);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    if (this.imagePreviews().length === 0) return;

    this.submitting.set(true);
    this.submitError.set(null);
    this.submitSuccess.set(false);

    const v = this.form.getRawValue();

    const factoryData = {
      name: v.name,
      address: v.address,
      countryId: v.countryId,
      cityId: v.cityId,
      latitude: v.latitude,
      longitude: v.longitude,
    };

    const fd = new FormData();
    fd.append('data', new Blob([JSON.stringify(factoryData)], { type: 'application/json' }));

    this.imagePreviews().forEach((img, idx) => {
      fd.append('images', img.file, img.file.name || `factory-${factoryData.name}-${idx}.jpg`);
    });

    this.factoryService.createFactory(fd).subscribe({
      next: () => {
        this.submitting.set(false);
        this.submitSuccess.set(true);
        this.form.reset();
        this.router.navigate(['/factories']);
      },
      error: (err) => {
        this.submitting.set(false);
        this.submitError.set(err?.error?.error || 'An error occurred.');
      },
    });
  }
}
