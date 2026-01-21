import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Warehouse } from '../../models/warehouse.model';

@Component({
  selector: 'app-warehouses.component',
  standalone: false,
  templateUrl: './warehouses.component.html',
})
export class WarehousesComponent implements OnInit {
  warehouses: Warehouse[] = [];
  pageSize = 5;
  currentPage = 1;

  constructor(private router: Router) {}

  ngOnInit(): void {
    // Mock data for now
    this.warehouses = []
  }

  get paginatedWarehouses(): Warehouse[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.warehouses.slice(start, start + this.pageSize);
  }

  goToDetails(id: number): void {
    this.router.navigate(['/warehouses', id]);
  }

  nextPage(): void {
    if (this.currentPage * this.pageSize < this.warehouses.length) {
      this.currentPage++;
    }
  }

  prevPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
    }
  }
}
