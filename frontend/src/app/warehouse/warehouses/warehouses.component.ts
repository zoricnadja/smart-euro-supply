import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Warehouse, WarehouseFilters } from '../../models/warehouse.model';
import { WarehouseService } from '../../services/warehouse.service';
import { debounceTime, distinctUntilChanged, firstValueFrom, Subject, takeUntil } from 'rxjs';
import { ConfirmDialogData, ConfirmDialogComponent } from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { MatDialog } from '@angular/material/dialog';
import { AddressService } from '../../services/address.service';
import { Country, City } from '../../models/address.model';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { MaterialModule } from '../../infrastructure/material/material-module';

@Component({
  selector: 'app-warehouses',
  standalone: true,
  templateUrl: './warehouses.component.html',
  styleUrl: './warehouses.component.scss',
  imports: [
    ReactiveFormsModule,
    MaterialModule,
    FormsModule,
  ]
})
export class WarehousesComponent implements OnInit {

  warehouses: Warehouse[] = [];

  pageSize = 5;
  currentPage = 0;
  totalPages = 0;
  totalItems = 0;

  filters: WarehouseFilters = {
    sortBy: 'name',
    sortDirection: 'asc'
  };

  searchTerm = '';
  selectedCountryIds: number[] = [];
  selectedCityIds: number[] = [];

  countries: Country[] = [];
  allCities: City[] = [];
  availableCities: City[] = [];

  private searchSubject = new Subject<string>();
  private destroy$ = new Subject<void>();
  
  constructor(
    private router: Router, 
    private warehouseService: WarehouseService,
    private cdr: ChangeDetectorRef,
    private dialog: MatDialog,
    private addressService: AddressService
  ) {
    this.searchSubject.pipe(
      debounceTime(400),
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe(searchTerm => {
      this.filters.search = searchTerm || undefined;
      this.currentPage = 0;
      this.loadWarehouses();
    });
  }

  ngOnInit(): void {
    this.loadWarehouses();
    this.loadFilterData();
  }

  private loadWarehouses(): void {
    this.warehouseService.getWarehouses(this.currentPage, this.pageSize, this.filters)
      .subscribe({
        next: (page) => {
          this.warehouses = page.content;
          this.totalItems = page.totalElements;
          this.totalPages = page.totalPages;
          this.cdr.detectChanges();
        },
        error: (error) => console.error('Error loading warehouses:', error)
      });
  }

  private loadFilterData() {
    this.addressService.getCountriesAndCities().subscribe({
      next: (data) => {
        this.countries = data.countries,
        this.availableCities = data.cities;
        this.allCities = data.cities;
        this.cdr.detectChanges()
      },
      error: () => console.error('Error loading data for filter'),
    });
  }

   onCountryChange(countryIds: number[]): void {
    this.selectedCountryIds = countryIds;
    this.filters.countryIds = countryIds.length > 0 ? countryIds : undefined;
    
    // Filter cities based on selected countries
    this.updateAvailableCities();
    
    // Remove city selections that are not in the selected countries
    if (countryIds.length > 0) {
      this.selectedCityIds = this.selectedCityIds.filter(cityId => {
        const city = this.allCities.find(c => c.id === cityId);
        return city && countryIds.includes(city.countryId);
      });
    }
    
    this.filters.cityIds = this.selectedCityIds.length > 0 ? this.selectedCityIds : undefined;
    this.currentPage = 0;
    this.loadWarehouses();
  }

  onCityChange(cityIds: number[]): void {
    this.selectedCityIds = cityIds;
    this.filters.cityIds = cityIds.length > 0 ? cityIds : undefined;
    this.currentPage = 0;
    this.loadWarehouses();
  }
  
  private updateAvailableCities(): void {
    if (this.selectedCountryIds.length > 0) {
      console.log(this.selectedCountryIds)
      console.log(this.availableCities)
      this.availableCities = this.allCities.filter(city => {
        return this.selectedCountryIds.includes(city.countryId)
     } );
    } else {
      this.availableCities = this.allCities;
    }
  }

  onSearchChange(searchTerm: string): void {
    this.searchTerm = searchTerm;
    this.searchSubject.next(searchTerm);
  }

  onSortChange(sortBy: 'name' | 'country.name' | 'city.name'): void {
    if (this.filters.sortBy === sortBy) {
      // Toggle direction if same field
      this.filters.sortDirection = this.filters.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.filters.sortBy = sortBy;
      this.filters.sortDirection = 'asc';
    }
    this.currentPage = 0;
    this.loadWarehouses();
  }

  toggleSortDirection(): void {
    this.filters.sortDirection = this.filters.sortDirection === 'asc' ? 'desc' : 'asc';
    this.loadWarehouses();
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.selectedCountryIds = [];
    this.selectedCityIds = [];
    this.filters = {
      sortBy: 'name',
      sortDirection: 'asc'
    };
    this.updateAvailableCities();
    this.currentPage = 0;
    this.loadWarehouses();
  }

  getSelectedCountryNames(): string {
    if (this.selectedCountryIds.length === 0) return 'All Countries';
    if (this.selectedCountryIds.length === 1) {
      const country = this.countries.find(c => c.id === this.selectedCountryIds[0]);
      return country?.name || '';
    }
    return `${this.selectedCountryIds.length} countries selected`;
  }

  getSelectedCityNames(): string {
    if (this.selectedCityIds.length === 0) return 'All Cities';
    if (this.selectedCityIds.length === 1) {
      const city = this.availableCities.find(c => c.id === this.selectedCityIds[0]);
      return city?.name || '';
    }
    return `${this.selectedCityIds.length} cities selected`;
  }

    removeCountry(countryId: number): void {
    this.selectedCountryIds = this.selectedCountryIds.filter(id => id !== countryId);
    this.onCountryChange(this.selectedCountryIds);
  }

  removeCity(cityId: number): void {
    this.selectedCityIds = this.selectedCityIds.filter(id => id !== cityId);
    this.onCityChange(this.selectedCityIds);
  }

  getCountryName(countryId: number): string {
    return this.countries.find(c => c.id === countryId)?.name || '';
  }

  getCityName(cityId: number): string {
    return this.availableCities.find(c => c.id === cityId)?.name || '';
  }

  clearSearch(): void {
    this.searchTerm = '';
    this.onSearchChange('');
  }

  goToDetails(id: number): void {
    this.router.navigate(['/warehouses', id]);
  }

  createNewWarehouse() {
    this.router.navigate(['/warehouses/new']);
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadWarehouses();
    }
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadWarehouses();
    }
  }

  async delete(index: number): Promise<void> {
    const warehouse = this.warehouses[index];
    if (!warehouse) {
      console.error('Warehouse not found at index:', index);
      return;
    }
    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: 'Are you sure you want to delete warehouse - ' + warehouse.name + '? This action cannot be undone.',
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
      this.warehouseService.deleteWarehouse(warehouse.id!).subscribe({
        next: () => {
          this.loadWarehouses();
        },
        error: (error: Error) => console.error('Error deleting warehouse:', error)
      });
    } else {
      dialogRef.close();
    }
  }
}
