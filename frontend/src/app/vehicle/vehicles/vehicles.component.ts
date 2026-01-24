import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Vehicle, VehicleFilters, VehicleBrand, VehicleModel } from '../../models/vehicle.model';
import { VehicleService } from '../../services/vehicle.service';
import { debounceTime, distinctUntilChanged, Subject, takeUntil, firstValueFrom } from 'rxjs';
import { MatDialog } from '@angular/material/dialog';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { MaterialModule } from '../../infrastructure/material/material-module';
import { ConfirmDialogComponent, ConfirmDialogData } from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { Page } from '../../models/page.model';
import { MatSnackBar } from '@angular/material/snack-bar';

@Component({
  selector: 'app-vehicles',
  standalone: true,
  templateUrl: './vehicles.component.html',
  styleUrl: './vehicles.component.scss',
  imports: [
    ReactiveFormsModule,
    MaterialModule,
    FormsModule,
  ]
})
export class VehiclesComponent implements OnInit {

  vehicles: Vehicle[] = [];

  pageSize = 5;
  currentPage = 0;
  totalPages = 0;
  totalItems = 0;

  filters: VehicleFilters = {
    sortBy: 'licensePlate',
    sortDirection: 'asc'
  };

  searchTerm = '';
  selectedBrandIds: number[] = [];
  selectedModelIds: number[] = [];
  minWeightLimit?: number;
  maxWeightLimit?: number;

  brands: VehicleBrand[] = [];
  allModels: VehicleModel[] = [];
  availableModels: VehicleModel[] = [];

  private searchSubject = new Subject<string>();
  private destroy$ = new Subject<void>();

  constructor(
    private router: Router,
    private vehicleService: VehicleService,
    private cdr: ChangeDetectorRef,
    private dialog: MatDialog,
    private snackBar: MatSnackBar
  ) {
    this.searchSubject.pipe(
      debounceTime(400),
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe(searchTerm => {
      this.filters.search = searchTerm || undefined;
      this.currentPage = 0;
      this.loadVehicles();
    });
  }

  ngOnInit(): void {
    this.loadVehicles();
    this.loadFilterData();
  }

  public loadVehicles(): void {
    this.vehicleService.getVehicles(this.currentPage, this.pageSize, this.filters)
      .subscribe({
        next: (page: Page<Vehicle>) => {
          this.vehicles = page.content;
          this.totalItems = page.totalElements;
          this.totalPages = page.totalPages;
          this.cdr.detectChanges();
        },
        error: (error: unknown) => console.error('Error loading vehicles:', error)
      });
  }

  private loadFilterData() {
    this.vehicleService.getVehicleBrands().subscribe({
      next: (brands) => {
        this.brands = brands;
        this.cdr.detectChanges();
      },
      error: () => console.error('Error loading brands for filter'),
    });

    // Load all models (could be filtered by brand selection later)
    // We'll load models for each brand on demand when brand selection changes
  }

  onBrandChange(brandIds: number[]): void {
    this.selectedBrandIds = brandIds;
    this.filters.brandIds = brandIds.length > 0 ? brandIds : undefined;

    // Update available models according to selected brands
    if (brandIds.length > 0) {
      // Fetch models for the first selected brand (backend may expose batch endpoint;
      // for simplicity we fetch models for the first brand and also clear selected models not matching)
      const brandId = brandIds[0];
      this.vehicleService.getVehicleModels(brandId).subscribe({
        next: (models) => {
          this.availableModels = models;
          this.allModels = models;
          // Remove selectedModelIds not present in availableModels
          this.selectedModelIds = this.selectedModelIds.filter(mid => this.availableModels.some(m => m.id === mid));
          this.filters.modelIds = this.selectedModelIds.length > 0 ? this.selectedModelIds : undefined;
          this.currentPage = 0;
          this.loadVehicles();
        },
        error: () => {
          this.availableModels = [];
          this.cdr.detectChanges();
        }
      });
    } else {
      this.availableModels = this.allModels;
      this.filters.modelIds = undefined;
      this.currentPage = 0;
      this.loadVehicles();
    }
  }

  onModelChange(modelIds: number[]): void {
    this.selectedModelIds = modelIds;
    this.filters.modelIds = modelIds.length > 0 ? modelIds : undefined;
    this.currentPage = 0;
    this.loadVehicles();
  }

  onSearchChange(searchTerm: string): void {
    this.searchTerm = searchTerm;
    this.searchSubject.next(searchTerm);
  }

  onWeightLimitChange(): void {
    if (this.minWeightLimit !== undefined) {
      this.filters.minWeightLimit = this.minWeightLimit;
    } else {
      delete this.filters.minWeightLimit;
    }
    if (this.maxWeightLimit !== undefined) {
      this.filters.maxWeightLimit = this.maxWeightLimit;
    } else {
      delete this.filters.maxWeightLimit;
    }
    this.currentPage = 0;
    this.loadVehicles();
  }

  clearMinWeight(): void {
    this.minWeightLimit = undefined;
    delete this.filters.minWeightLimit;
    this.currentPage = 0;
    this.loadVehicles();
  }

  clearMaxWeight(): void {
    this.maxWeightLimit = undefined;
    delete this.filters.maxWeightLimit;
    this.currentPage = 0;
    this.loadVehicles();
  }

  onSortChange(sortBy: 'licensePlate' | 'brand.name' | 'model.name'): void {
    if (this.filters.sortBy === sortBy) {
      this.filters.sortDirection = this.filters.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.filters.sortBy = sortBy;
      this.filters.sortDirection = 'asc';
    }
    this.currentPage = 0;
    this.loadVehicles();
  }

  toggleSortDirection(): void {
    this.filters.sortDirection = this.filters.sortDirection === 'asc' ? 'desc' : 'asc';
    this.loadVehicles();
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.selectedBrandIds = [];
    this.selectedModelIds = [];
    this.minWeightLimit = undefined;
    this.maxWeightLimit = undefined;
    this.filters = {
      sortBy: 'licensePlate',
      sortDirection: 'asc'
    };
    this.availableModels = this.allModels;
    this.currentPage = 0;
    this.loadVehicles();
  }

  getSelectedBrandNames(): string {
    if (this.selectedBrandIds.length === 0) return 'All Brands';
    if (this.selectedBrandIds.length === 1) {
      const b = this.brands.find(c => c.id === this.selectedBrandIds[0]);
      return b?.name || '';
    }
    return `${this.selectedBrandIds.length} brands selected`;
  }

  getSelectedModelNames(): string {
    if (this.selectedModelIds.length === 0) return 'All Models';
    if (this.selectedModelIds.length === 1) {
      const m = this.availableModels.find(c => c.id === this.selectedModelIds[0]);
      return m?.name || '';
    }
    return `${this.selectedModelIds.length} models selected`;
  }

  getBrandName(brandId: number): string {
    return this.brands.find(b => b.id === brandId)?.name || '';
  }

  getModelName(modelId: number): string {
    return this.availableModels.find(m => m.id === modelId)?.name || '';
  }

  removeBrand(brandId: number): void {
    this.selectedBrandIds = this.selectedBrandIds.filter(id => id !== brandId);
    this.onBrandChange(this.selectedBrandIds);
  }

  removeModel(modelId: number): void {
    this.selectedModelIds = this.selectedModelIds.filter(id => id !== modelId);
    this.onModelChange(this.selectedModelIds);
  }

  clearSearch(): void {
    this.searchTerm = '';
    this.onSearchChange('');
  }

  goToDetails(id: number): void {
    this.router.navigate(['/vehicles', id]);
  }

  createNewVehicle() {
    this.router.navigate(['/create-vehicle']);
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadVehicles();
    }
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadVehicles();
    }
  }

  async delete(index: number): Promise<void> {
    const vehicle = this.vehicles[index];
    if (!vehicle) {
      console.error('Vehicle not found at index:', index);
      return;
    }
    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: 'Are you sure you want to delete vehicle - ' + vehicle.licensePlate + '? This action cannot be undone.',
      confirmText: 'Delete',
      cancelText: 'Cancel',
    };

    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      width: '420px',
      data,
      disableClose: true,
    });

    const confirmed = await firstValueFrom(dialogRef.afterClosed());
    if (confirmed) {
      this.vehicleService.deleteVehicle(vehicle.id!).subscribe({
        next: () => {
          this.loadVehicles();
          this.snackBar.open('Vehicle deleted successfully', 'Close', { duration: 3000 });
        },
        error: (error: Error) => console.error('Error deleting vehicle:', error)
      });
    } else {
      dialogRef.close();
    }
  }
}
