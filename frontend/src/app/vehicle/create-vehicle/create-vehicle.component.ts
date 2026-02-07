import {Component, computed, ElementRef, OnInit, signal, ViewChild} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {VehicleService} from '../../services/vehicle.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import {VehicleBrand, VehicleModel} from '../../models/vehicle.model';
import {Router} from '@angular/router';

type ImagePreview = { file: File; url: string };

@Component({
  selector: 'app-create-vehicle',
  standalone: false,
  templateUrl: './create-vehicle.component.html',
  styleUrl: './create-vehicle.component.scss',
})
export class CreateVehicleComponent implements OnInit{
  @ViewChild('mapContainer', { static: true }) mapContainer!: ElementRef<HTMLDivElement>;

  submitting = signal(false);
  submitError = signal<string | null>(null);
  submitSuccess = signal<boolean>(false);
  imagePreviews = signal<ImagePreview[]>([]);

  form = {} as FormGroup;

  vehicleBrands:VehicleBrand[] = [];
  vehicleModels:VehicleModel[] = [];

  imagesCount = computed(() => this.imagePreviews().length);

  readonly MAX_IMAGES = 8;
  readonly MAX_IMAGE_MB = 5;
  readonly ACCEPTED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'];

  private fb: FormBuilder;

  constructor(
    fb: FormBuilder,
    private vehicleService: VehicleService,
    private snackBar: MatSnackBar,
    private router: Router,
  ) {
    this.fb = fb;
  }

  ngOnInit(): void {
    this.loadBrands()
    this.form = this.fb.group({
      licensePlate: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
      weightLimit: [null as number | null, Validators.required],
      brandId: [null as number | null, Validators.required],
      modelId: [null as number | null, Validators.required],
    });


    this.form.get('brandId')!.valueChanges.subscribe((brandId) => {
      this.form.get('modelId')!.reset();
      this.vehicleModels = [];
      if (brandId) {
        this.loadModels(brandId);
      }
    });
  }

  private loadBrands() {
    this.vehicleService.getVehicleBrands().subscribe({
      next: (data) => this.vehicleBrands = data,
      error: () => console.error('Error loading brands'),
    });
  }

  private loadModels(brandId: number) {
    this.vehicleService.getVehicleModels(brandId).subscribe({
      next: (data) => this.vehicleModels = data,
      error: () => console.error('Error loading models'),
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

    const vehicleData = {
      licensePlate: formValue.licensePlate,
      weightLimit: formValue.weightLimit,
      modelId: formValue.modelId,
    };

    fd.append('data', new Blob([JSON.stringify(vehicleData)], { type: 'application/json' }));

    this.imagePreviews().forEach((img, idx) => {
      fd.append('images', img.file, img.file.name || `warehouse-${vehicleData.licensePlate}-${idx}.jpg`);
    });

    this.vehicleService.createVehicle(fd).subscribe({
      next: () => {
        this.submitting.set(false);
        this.submitSuccess.set(true);
        this.form.reset();
        this.imagePreviews.set([]);
        this.snackBar.open('Vehicle created successfully', 'Close', { duration: 3000 });
        this.router.navigate(['/vehicles']);

      },
      error: (err) => {
        this.submitting.set(false);
        this.submitError.set(err?.error?.message || 'An error occurred.');
      },
    });
  }

}
