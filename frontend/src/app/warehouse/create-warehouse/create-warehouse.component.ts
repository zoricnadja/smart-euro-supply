import {
  Component,
  ChangeDetectionStrategy,
  OnInit,
  AfterViewInit,
  ViewChild,
  ElementRef,
  signal,
  computed,
} from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import * as L from 'leaflet';
import { Country, City } from '../../models/address.model';
import { WarehouseService } from '../../services/warehouse.service';
import { AddressService } from '../../services/address.service';

type ImagePreview = { file: File; url: string };

@Component({
  selector: 'app-create-warehouse',
  standalone: false,
  templateUrl: './create-warehouse.component.html',
  styleUrl: './create-warehouse.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CreateWarehouseComponent implements OnInit, AfterViewInit {
  @ViewChild('mapContainer', { static: true }) mapContainer!: ElementRef<HTMLDivElement>;
  private map!: L.Map;
  private marker: L.Marker | null = null;

  countries: Country[] = [];
  cities: City[] = [];

  // UI state
  submitting = signal(false);
  submitError = signal<string | null>(null);
  submitSuccess = signal<boolean>(false);
  imagePreviews = signal<ImagePreview[]>([]);

  // Reactive Form
  form = {} as FormGroup;

  // Derived state
  imagesCount = computed(() => this.imagePreviews().length);
  canSubmit = computed(() => this.form.valid && !this.submitting());

  // Config
  readonly MAX_IMAGES = 8;
  readonly MAX_IMAGE_MB = 5;
  readonly ACCEPTED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'];

  constructor(
    private fb: FormBuilder,
    private warehouseService: WarehouseService,
    private addressService: AddressService
  ) {}

  ngOnInit(): void {
    this.loadCountries();
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      address: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(200)]],
      countryId: [null as number | null, Validators.required],
      cityId: [null as number | null, Validators.required],
      description: [''],
      latitude: [null as number | null, Validators.required],
      longitude: [null as number | null, Validators.required],
    });
    // When country changes, load cities
    this.form.get('countryId')!.valueChanges.subscribe((countryId) => {
      this.form.get('cityId')!.reset();
      this.cities = [];
      if (countryId) {
        this.loadCities(countryId);
      }
    });
  }

  ngAfterViewInit(): void {
    // Initialize Leaflet map (center on Serbia as a sensible default)
    this.map = L.map(this.mapContainer.nativeElement, {
      zoomControl: true,
      attributionControl: true
    }).setView([44.0165, 21.0059], 7);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    }).addTo(this.map);

    // Click to place / move marker
    this.map.on('click', (e: L.LeafletMouseEvent) => {
      const { lat, lng } = e.latlng;
      this.setMarker(lat, lng);
      this.form.patchValue({ latitude: lat, longitude: lng });
    });

    // If you want geolocation to suggest start point:
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          const lat = pos.coords.latitude;
          const lng = pos.coords.longitude;
          this.map.setView([lat, lng], 12);
        },
        () => { /* ignore */ }
      );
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

      // Allow dragging the marker to fine-tune the location
      this.marker.on('moveend', (ev: any) => {
        const { lat, lng } = ev.target.getLatLng();
        this.form.patchValue({ latitude: lat, longitude: lng });
      });
    }
  }

  // --- API loads ---
  private loadCountries() {
    this.addressService.getCountries(0, 100).subscribe({
      next: (data) => (this.countries = data),
      error: () => { /* handle UI error if needed */ },
    });
  }

  private loadCities(countryId: number) {
    this.addressService.getCities(countryId, 0, 100).subscribe({
      next: (data) => (this.cities = data),
      error: () => { /* handle UI error if needed */ },
    });
  }

  // --- Images ---
  onFilesSelected(files: FileList | null) {
    if (!files) return;

    const current = this.imagePreviews();
    if (current.length >= this.MAX_IMAGES) return;

    const toAdd: ImagePreview[] = [];

    for (let i = 0; i < files.length; i++) {
      const file = files.item(i)!;

      // Validate type
      if (!this.ACCEPTED_IMAGE_TYPES.includes(file.type)) continue;

      // Validate size
      const sizeMb = file.size / (1024 * 1024);
      if (sizeMb > this.MAX_IMAGE_MB) continue;

      // Limit count
      if (current.length + toAdd.length >= this.MAX_IMAGES) break;

      const reader = new FileReader();
      reader.onload = () => {
        toAdd.push({ file, url: reader.result as string });
        // Update state after last load to minimize re-renders
        if (toAdd.length + current.length === Math.min(files.length, this.MAX_IMAGES)) {
          this.imagePreviews.set([...current, ...toAdd]);
        }
      };
      reader.readAsDataURL(file);
    }

    // Edge: if all rejected, force state update (no-op visually)
    if (toAdd.length === 0) {
      this.imagePreviews.set([...current]);
    }
  }

  removeImage(index: number) {
    const imgs = [...this.imagePreviews()];
    imgs.splice(index, 1);
    this.imagePreviews.set(imgs);
  }

  // --- Submit ---
  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.submitError.set(null);
    this.submitSuccess.set(false);

    const formValue = this.form.getRawValue();
    const fd = new FormData();

    // Append primitive fields
    fd.append('name', formValue.name!);
    fd.append('address', formValue.address!);
    fd.append('countryId', String(formValue.countryId!));
    fd.append('cityId', String(formValue.cityId!));
    if (formValue.description) fd.append('description', formValue.description);
    fd.append('latitude', String(formValue.latitude!));
    fd.append('longitude', String(formValue.longitude!));

    // Append images
    this.imagePreviews().forEach((img, idx) => {
      fd.append('images', img.file, img.file.name || `image-${idx}.jpg`);
    });

    this.warehouseService.createWarehouse(fd).subscribe({
      next: () => {
        this.submitting.set(false);
        this.submitSuccess.set(true);
        // Optionally reset form and images
        this.form.reset();
        this.imagePreviews.set([]);
        if (this.marker) {
          this.map.removeLayer(this.marker);
          this.marker = null;
        }
      },
      error: (err) => {
        this.submitting.set(false);
        this.submitError.set(err?.error?.message || 'Greška pri kreiranju magacina.');
      },
    });
  }
}
``
