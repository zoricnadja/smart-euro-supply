import {Component, computed, ElementRef, signal, ViewChild, OnDestroy, OnInit, AfterViewInit} from '@angular/core';
import * as L from 'leaflet';
import {City, Country} from '../../models/address.model';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {AddressService} from '../../services/address.service';
import {CompanyService} from '../../services/company.service';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';

type ImagePreview = { file: File; url: string };

@Component({
  selector: 'app-create-company',
  standalone: false,
  templateUrl: './create-company.component.html',
  styleUrl: './create-company.component.scss',
})
export class CreateCompanyComponent implements OnInit, AfterViewInit, OnDestroy {
  @ViewChild('mapContainer', { static: true }) mapContainer!: ElementRef<HTMLDivElement>;
  private map!: L.Map;
  private marker: L.Marker | null = null;

  countries: Country[] = [];
  cities: City[] = [];

  submitting = signal(false);
  submitError = signal<string | null>(null);
  submitSuccess = signal<boolean>(false);

  imagePreviews = signal<ImagePreview[]>([]);
  proofPreviews = signal<ImagePreview[]>([]);

  proofsCount = computed(() => this.proofPreviews().length);
  imagesCount = computed(() => this.imagePreviews().length);

  readonly MAX_IMAGES = 8;
  readonly MAX_IMAGE_MB = 5;
  readonly ACCEPTED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'];

  readonly PROOF_MAX = 5;
  readonly PROOF_MAX_MB = 10;
  readonly ACCEPTED_PROOF_MIMES = ['image/jpeg', 'image/png', 'image/webp', 'image/gif', 'application/pdf'];

  form = {} as FormGroup;

  constructor(
    private fb: FormBuilder,
    private companyService: CompanyService,
    private addressService: AddressService,
    private router: Router,
    private snackBar: MatSnackBar,
  ) {}

  ngOnInit(): void {
    this.loadCountries();
    this.form = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      address: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(200)]],
      countryId: [null as number | null, Validators.required],
      cityId: [null as number | null, Validators.required],
      latitude: [null as number | null, Validators.required],
      longitude: [null as number | null, Validators.required],
    });

    this.form.get('countryId')!.valueChanges.subscribe((countryId) => {
      this.form.get('cityId')!.reset();
      this.cities = [];
      if (countryId) {
        this.loadCities(countryId);
      }
    });
  }

  ngAfterViewInit(): void {
    this.map = L.map(this.mapContainer.nativeElement, {
      zoomControl: true,
      attributionControl: true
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
      navigator.geolocation.getCurrentPosition(
        (pos) => {
          const lat = pos.coords.latitude;
          const lng = pos.coords.longitude;
          this.map.setView([lat, lng], 12);
        },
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

      this.marker.on('moveend', (ev: any) => {
        const { lat, lng } = ev.target.getLatLng();
        this.form.patchValue({ latitude: lat, longitude: lng });
      });
    }
  }

  private loadCountries() {
    this.addressService.getCountries().subscribe({
      next: (data) => {
        this.countries = data;
      },
      error: () => console.error('Error loading countries'),
    });
  }

  private loadCities(countryId: number) {
    this.addressService.getCities(countryId).subscribe({
      next: (data) => {
        this.cities = data;
      },
      error: () => console.error('Error loading cities'),
    });
  }

  async onFilesSelected(event: Event) {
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

      // Validate type
      if (!this.ACCEPTED_IMAGE_TYPES.includes(file.type)) {
        console.error(`File ${file.name}: Invalid type ${file.type}`);
        continue;
      }

      // Validate size
      const sizeMb = file.size / (1024 * 1024);
      if (sizeMb > this.MAX_IMAGE_MB) {
        console.error(`File ${file.name}: exceeds ${this.MAX_IMAGE_MB}MB`);
        continue;
      }

      validFiles.push(file);
    }
    let processedCount = 0;
    const newPreviews: ImagePreview[] = [];

    validFiles.forEach((file) => {
      const reader = new FileReader();
      console.log('Processing file:', file.name);
      reader.onload = () => {
        newPreviews.push({ file, url: reader.result as string });
        processedCount++;

        if (processedCount === validFiles.length) {
          this.imagePreviews.set([...current, ...newPreviews]);
          console.log('Images added:', newPreviews.length);
        }
      };

      reader.onerror = () => {
        console.error(`Error reading file: ${file.name}`);
        processedCount++;

        if (processedCount === validFiles.length && newPreviews.length > 0) {
          this.imagePreviews.set([...current, ...newPreviews]);
        }
      };

      reader.readAsDataURL(file);
    });

    input.value = '';
  }

  removeImage(index: number) {
    const imgs = [...this.imagePreviews()];
    imgs.splice(index, 1);
    this.imagePreviews.set(imgs);
  }

  onProofsSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const files = input.files;

    if (!files || files.length === 0) return;

    const current = this.proofPreviews();
    const availableSlots = this.PROOF_MAX - current.length;
    if (availableSlots <= 0) {
      input.value = '';
      return;
    }

    const filesToProcess = Math.min(files.length, availableSlots);
    const newPreviews: ImagePreview[] = [];

    for (let i = 0; i < filesToProcess; i++) {
      const file = files[i];

      // Validate type
      if (!this.ACCEPTED_PROOF_MIMES.includes(file.type)) {
        console.error(`File ${file.name}: Invalid type ${file.type}`);
        continue;
      }

      // Validate size
      const sizeMb = file.size / (1024 * 1024);
      if (sizeMb > this.PROOF_MAX_MB) {
        console.error(`File ${file.name}: exceeds ${this.PROOF_MAX_MB}MB`);
        continue;
      }

      const url = URL.createObjectURL(file);
      newPreviews.push({ file, url });
    }

    if (newPreviews.length > 0) {
      this.proofPreviews.set([...current, ...newPreviews]);
    }

    input.value = '';
  }

  removeProof(index: number) {
    const previews = [...this.proofPreviews()];
    const removed = previews.splice(index, 1);
    if (removed.length && removed[0].url) {
      try { URL.revokeObjectURL(removed[0].url); } catch { /* noop */ }
    }
    this.proofPreviews.set(previews);
  }

  ngOnDestroy(): void {
    this.proofPreviews().forEach(p => {
      try { URL.revokeObjectURL(p.url); } catch { }
    });
  }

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

    const companyData = {
      name: formValue.name,
      address: formValue.address,
      cityId: formValue.cityId,
      latitude: formValue.latitude,
      longitude: formValue.longitude,
    };

    fd.append('data', new Blob([JSON.stringify(companyData)], { type: 'application/json' }));

    // append images
    this.imagePreviews().forEach((img, idx) => {
      fd.append('images', img.file, img.file.name || `company-${companyData.name}-${idx}.jpg`);
    });

    // append proofs
    this.proofPreviews().forEach((p, idx) => {
      fd.append('proof', p.file, p.file.name || `proof-${idx}`);
    });

    this.companyService.createCompany(fd).subscribe({
      next: () => {
        this.submitting.set(false);
        this.submitSuccess.set(true);
        this.form.reset();
        this.imagePreviews.set([]);

        // revoke and clear proof previews
        this.proofPreviews().forEach(p => {
          try { URL.revokeObjectURL(p.url); } catch { /* noop */ }
        });
        this.proofPreviews.set([]);

        if (this.marker) {
          this.map.removeLayer(this.marker);
          this.marker = null;
        }

        this.snackBar.open('Company created successfully', 'Close', { duration: 3000 });
        this.router.navigate(['/companies']);
      },
      error: (err) => {
        this.submitting.set(false);
        const message = err?.error || 'An error occurred.';
        this.submitError.set(message);
        this.snackBar.open(message, 'Close', { duration: 5000 });
      },
    });
  }
}
