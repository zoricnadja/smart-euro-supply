import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Warehouse } from '../../models/warehouse.model';
import { WarehouseService } from '../../services/warehouse.service';

@Component({
  selector: 'app-warehouses.component',
  standalone: false,
  templateUrl: './warehouses.component.html',
})
export class WarehousesComponent implements OnInit {
  warehouses: Warehouse[] = [];
  pageSize = 5;
  currentPage = 0;
  totalPages = 0;
  totalItems = 0;

  constructor(
    private router: Router, 
    private warehouseService: WarehouseService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadWarehouses();
  }

  private loadWarehouses() {
    this.warehouseService.getWarehouses(this.currentPage, this.pageSize).subscribe({
      next: (page) => {
        this.warehouses = page.content;
        this.totalItems = page.totalElements;
        this.totalPages = page.totalPages;
        this.cdr.detectChanges();
        console.log('Warehouses loaded:', this.warehouses);
        console.log('Total items:', this.totalItems);
        console.log('Total pages:', this.totalPages);
      },
      error: (error) => console.error('Error fetching warehouses:', error)
    });
  }

  goToDetails(id: number): void {
    this.router.navigate(['/warehouses', id]);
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
}
