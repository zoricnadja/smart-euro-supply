import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  DestroyRef,
  inject,
  signal,
} from '@angular/core';
import { Router } from '@angular/router';
import { debounceTime, distinctUntilChanged, Subject, firstValueFrom } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Factory, FactoryFilters } from '../../models/factory.model';
import { FactoryService } from '../../services/factory.service';
import { MatDialog } from '@angular/material/dialog';
import {
  ConfirmDialogComponent,
  ConfirmDialogData,
} from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { AddressService } from '../../services/address.service';
import { City, Country } from '../../models/address.model';

@Component({
  selector: 'app-factory-list',
  standalone: false,
  templateUrl: './factory-list.component.html',
  styleUrl: './factory-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FactoryListComponent {
  private readonly router = inject(Router);
  private readonly factoryService = inject(FactoryService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly dialog = inject(MatDialog);
  private readonly addressService = inject(AddressService);
  private readonly destroyRef = inject(DestroyRef);

  factories = signal<Factory[]>([]);

  pageSize = 5;
  currentPage = 0;
  totalPages = 0;
  totalItems = 0;

  filters: FactoryFilters = {
    sortBy: 'name',
    sortDirection: 'asc',
  };

  searchTerm = signal<string>('');
  selectedCountryIds: number[] = [];
  selectedCityIds: number[] = [];

  countries = signal<Country[]>([]);
  allCities = signal<City[]>([]);
  availableCities = signal<City[]>([]);

  private readonly searchSubject = new Subject<string>();

  constructor() {
    this.searchSubject
      .pipe(debounceTime(400), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((term) => {
        this.filters.search = term || undefined;
        this.currentPage = 0;
        this.loadFactories();
      });

    this.loadFactories();
    this.loadFilterData();
  }

  private loadFactories(): void {
    this.factoryService.getFactories(this.currentPage, this.pageSize, this.filters).subscribe({
      next: (page) => {
        this.factories.set(page.content);
        this.totalItems = page.totalElements;
        this.totalPages = page.totalPages;
        this.cdr.detectChanges();
      },
      error: (error) => console.error('Error loading factories:', error),
    });
  }

  private loadFilterData(): void {
    this.addressService.getCountriesAndCities().subscribe({
      next: (data) => {
        this.countries.set(data.countries);
        this.allCities.set(data.cities);
        this.availableCities.set(data.cities);
        this.cdr.detectChanges();
      },
      error: () => console.error('Error loading data for filter'),
    });
  }

  onCountryChange(countryIds: number[]): void {
    this.selectedCountryIds = countryIds;
    this.filters.countryIds = countryIds.length > 0 ? countryIds : undefined;

    this.updateAvailableCities();

    if (countryIds.length > 0) {
      this.selectedCityIds = this.selectedCityIds.filter((cityId) => {
        const city = this.allCities().find((c) => c.id === cityId);
        return !!city && countryIds.includes(city.countryId);
      });
    }

    this.filters.cityIds = this.selectedCityIds.length > 0 ? this.selectedCityIds : undefined;
    this.currentPage = 0;
    this.loadFactories();
  }

  onCityChange(cityIds: number[]): void {
    this.selectedCityIds = cityIds;
    this.filters.cityIds = cityIds.length > 0 ? cityIds : undefined;
    this.currentPage = 0;
    this.loadFactories();
  }

  private updateAvailableCities(): void {
    if (this.selectedCountryIds.length > 0) {
      this.availableCities.set(
        this.allCities().filter((city) => this.selectedCountryIds.includes(city.countryId)),
      );
    } else {
      this.availableCities.set(this.allCities());
    }
  }

  onSearchChange(searchTerm: string): void {
    this.searchTerm.set(searchTerm);
    this.searchSubject.next(searchTerm);
  }

  onSortChange(sortBy: 'name' | 'country.name' | 'city.name'): void {
    if (this.filters.sortBy === sortBy) {
      this.filters.sortDirection = this.filters.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.filters.sortBy = sortBy;
      this.filters.sortDirection = 'asc';
    }
    this.currentPage = 0;
    this.loadFactories();
  }

  toggleSortDirection(): void {
    this.filters.sortDirection = this.filters.sortDirection === 'asc' ? 'desc' : 'asc';
    this.loadFactories();
  }

  clearFilters(): void {
    this.searchTerm.set('');
    this.selectedCountryIds = [];
    this.selectedCityIds = [];
    this.filters = { sortBy: 'name', sortDirection: 'asc' };
    this.updateAvailableCities();
    this.currentPage = 0;
    this.loadFactories();
  }

  clearSearch(): void {
    this.searchTerm.set('');
    this.onSearchChange('');
  }

  getSelectedCountryNames(): string {
    if (this.selectedCountryIds.length === 0) return 'All Countries';
    if (this.selectedCountryIds.length === 1) {
      const country = this.countries().find((c) => c.id === this.selectedCountryIds[0]);
      return country?.name || '';
    }
    return `${this.selectedCountryIds.length} countries selected`;
  }

  getSelectedCityNames(): string {
    if (this.selectedCityIds.length === 0) return 'All Cities';
    if (this.selectedCityIds.length === 1) {
      const city = this.availableCities().find((c) => c.id === this.selectedCityIds[0]);
      return city?.name || '';
    }
    return `${this.selectedCityIds.length} cities selected`;
  }

  removeCountry(countryId: number): void {
    this.selectedCountryIds = this.selectedCountryIds.filter((id) => id !== countryId);
    this.onCountryChange(this.selectedCountryIds);
  }

  removeCity(cityId: number): void {
    this.selectedCityIds = this.selectedCityIds.filter((id) => id !== cityId);
    this.onCityChange(this.selectedCityIds);
  }

  getCountryName(countryId: number): string {
    return this.countries().find((c) => c.id === countryId)?.name || '';
  }

  getCityName(cityId: number): string {
    return this.availableCities().find((c) => c.id === cityId)?.name || '';
  }

  goToDetails(id: number): void {
    this.router.navigate(['/factories', id]);
  }

  createNewFactory(): void {
    this.router.navigate(['/factories/new']);
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadFactories();
    }
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadFactories();
    }
  }

  async delete(index: number): Promise<void> {
    const factory = this.factories()[index];
    if (!factory?.id) return;

    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: `Are you sure you want to delete factory - ${factory.name}? This action cannot be undone.`,
      confirmText: 'Delete',
      cancelText: 'Cancel',
    };

    const dialogRef = this.dialog.open(ConfirmDialogComponent, {
      width: '420px',
      data,
      disableClose: true,
    });

    const confirmed = await firstValueFrom(dialogRef.afterClosed());
    if (!confirmed) return;

    this.factoryService.deleteFactory(factory.id).subscribe({
      next: () => this.loadFactories(),
      error: (error) => console.error('Error deleting factory:', error),
    });
  }
}
