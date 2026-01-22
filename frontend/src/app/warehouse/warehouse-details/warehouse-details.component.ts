import { Component, OnInit, signal, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Warehouse, Sector } from '../../models/warehouse.model';
import { WarehouseService } from '../../services/warehouse.service';

interface ImagePreview {
  url: string;
  file?: File;
}

@Component({
  selector: 'app-warehouse-details',
  standalone: false,
  templateUrl: './warehouse-details.component.html',
  styleUrls: ['./warehouse-details.component.scss']
})
export class WarehouseDetailsComponent implements OnInit {
  warehouse: Warehouse | null = null;
  warehouseId: number = 0;

  // Edit modes
  isEditingImages = false;
  isEditingBasicInfo = false;
  editingSectorIndex: number | null = null;
  isAddingSector = false;

  // Image editing
  readonly MAX_IMAGES = 10;
  imagePreviews = signal<ImagePreview[]>([]);
  newImageFiles = signal<File[]>([]);
  imagesToDelete = signal<string[]>([]);

  editedWarehouse: Warehouse = {
    name: '',
    address: '',
    country: {
      id: 0,
      name: ''
    },
    city: {
      id: 0,
      name: '',
      countryId: 0
    },
    longitude: 0,
    latitude: 0,
    sectors: [],
    imageUrls: []
  };

  editedSector: Sector = {
    name: '',
    description: '',
    lastMeasuredTemperature: 0,
    temperatureSetpoint: 0
  };
  newSector: Sector = {
    name: '',
    description: '',
    lastMeasuredTemperature: 0,
    temperatureSetpoint: 0
  };

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private warehouseService: WarehouseService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.route.params.subscribe(params => {
      this.warehouseId = +params['id'];
      this.loadWarehouse(this.warehouseId);
    });
  }

  private loadWarehouse(id: number): void {
    this.warehouseService.getWarehouseById(id).subscribe({
        next: (data) => {
          this.warehouse = data;
        
        this.cdr.detectChanges();
      },
      error: (error) => console.error('Error fetching warehouse:', error)
    });
  }

  editImages(): void {
    this.isEditingImages = true;
    
    const existingPreviews = (this.warehouse?.imageUrls || []).map(url => ({
      url: url
    }));
    this.imagePreviews.set(existingPreviews);
    this.newImageFiles.set([]);
    this.imagesToDelete.set([]);
  }

  onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files) return;

    const files = Array.from(input.files);
    const currentCount = this.imagePreviews().length;
    const availableSlots = this.MAX_IMAGES - currentCount;
    const filesToAdd = files.slice(0, availableSlots);

    filesToAdd.forEach(file => {
      const reader = new FileReader();
      reader.onload = (e) => {
        this.imagePreviews.update(previews => [
          ...previews,
          { url: e.target?.result as string, file }
        ]);
        this.newImageFiles.update(files => [...files, file]);
      };
      reader.readAsDataURL(file);
    });

    input.value = '';
  }

  removeImage(index: number): void {
    const preview = this.imagePreviews()[index];
    
    if (!preview.file && this.warehouse?.imageUrls?.includes(preview.url)) {
      this.imagesToDelete.update(urls => [...urls, preview.url]);
    }
    
    if (preview.file) {
      this.newImageFiles.update(files => 
        files.filter(f => f !== preview.file)
      );
    }

    this.imagePreviews.update(previews => 
      previews.filter((_, i) => i !== index)
    );
  }

  imagesCount(): number {
    return this.imagePreviews().length;
  }

  saveImages(): void {
    if (!this.warehouse?.id) return;

    const formData = new FormData();
    let newImages = 
    
    this.newImageFiles().forEach(file => {
      formData.append('images', file);
    });

    this.imagesToDelete().forEach(url => {
      formData.append('imagesToDelete', url);
    });

    this.warehouseService.updateWarehouseImages(this.warehouse.id, formData).subscribe({
      next: (warehouse) => {
        this.isEditingImages = false;
        this.warehouse = warehouse;        
      },
      error: (error) => console.error('Error updating images:', error)
    });
  }

  cancelImageEdit(): void {
    this.isEditingImages = false;
    this.imagePreviews.set([]);
    this.newImageFiles.set([]);
    this.imagesToDelete.set([]);
  }

  editBasicInfo(): void {
    this.isEditingBasicInfo = true;
    this.editedWarehouse = { ...this.warehouse! };
  }

  saveBasicInfo(): void {
    if (!this.warehouse?.id) return;

    this.warehouseService.updateWarehouse(this.editedWarehouse).subscribe({
      next: (warehouse) => {
        this.isEditingBasicInfo = false;
        this.warehouse = warehouse;
      },
      error: (error) => console.error('Error updating warehouse:', error)
    });
  }

  cancelBasicInfoEdit(): void {
    this.isEditingBasicInfo = false;
    this.editedWarehouse = {
    id: 0,
    name: '',
    address: '',
    country: {
      id: 0,
      name: ''
    },
    city: {
      id: 0,
      name: '',
      countryId: 0
    },
    longitude: 0,
    latitude: 0,
    sectors: [],
    imageUrls: []
  };
  }

  // ==================== SECTOR MANAGEMENT ====================

  addSector(): void {
    this.isAddingSector = true;
    this.newSector = {
      name: '',
      description: '',
      lastMeasuredTemperature: 0,
      temperatureSetpoint: 0
    };
  }

  saveNewSector(): void {
    if (!this.warehouse?.id) return;

    this.warehouseService.addSector(this.newSector, this.warehouse.id).subscribe({
      next: () => {
        this.isAddingSector = false;
        this.newSector = {
          name: '',
          description: '',
          lastMeasuredTemperature: 0,
          temperatureSetpoint: 0
        };
      },
      error: (error) => console.error('Error adding sector:', error)
    });
  }

  cancelAddSector(): void {
    this.isAddingSector = false;
    this.newSector =   {
      name: '',
      description: '',
      lastMeasuredTemperature: 0,
      temperatureSetpoint: 0
    };
  }

  editSector(index: number): void {
    this.editingSectorIndex = index;
    this.editedSector = { ...this.warehouse!.sectors[index] };
  }

  saveSector(): void {
    if (!this.warehouse?.id || this.editingSectorIndex === null) return;

    const sectorId = this.warehouse.sectors[this.editingSectorIndex].id;

    this.warehouseService.updateSector(this.editedSector, this.warehouse.id).subscribe({
      next: (sector) => {
        this.editingSectorIndex = null;
        this.editedSector = {
          name: '',
          description: '',
          lastMeasuredTemperature: 0,
          temperatureSetpoint: 0
        };
        this.warehouse?.sectors.map((w, _) => w.id === sector.id ? sector : w);
      },
      error: (error) => console.error('Error updating sector:', error)
    });
  }

  cancelSectorEdit(): void {
    this.editingSectorIndex = null;
    this.editedSector = {
      name: '',
      description: '',
      lastMeasuredTemperature: 0,
      temperatureSetpoint: 0
    };
  }

  deleteSector(index: number): void {
    if (!this.warehouse?.id) return;

    const sector = this.warehouse.sectors[index];
    
    if (confirm(`Are you sure you want to delete sector "${sector.name}"?`)) {
      this.warehouseService.deleteSector(sector.id!, this.warehouse.id).subscribe({
        next: (warehouse) => {
          this.warehouse = warehouse;
        },
        error: (error) => console.error('Error deleting sector:', error)
      });
    }
  }

  // ==================== WAREHOUSE DELETION ====================

  deleteWarehouse(): void {
    if (!this.warehouse?.id) return;

    if (confirm(`Are you sure you want to delete warehouse "${this.warehouse.name}"? This action cannot be undone.`)) {
      this.warehouseService.deleteWarehouse(this.warehouse.id).subscribe({
        next: () => {
          this.router.navigate(['/warehouses']);
        },
        error: (error) => console.error('Error deleting warehouse:', error)
      });
    }
  }
}