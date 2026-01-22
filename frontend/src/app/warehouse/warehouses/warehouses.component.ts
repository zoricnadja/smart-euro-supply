import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Warehouse } from '../../models/warehouse.model';
import { WarehouseService } from '../../services/warehouse.service';
import { firstValueFrom } from 'rxjs';
import { ConfirmDialogData, ConfirmDialogComponent } from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { MatDialog } from '@angular/material/dialog';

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
    private cdr: ChangeDetectorRef,
    private dialog: MatDialog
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
          console.log('Warehouse deleted');
          this.loadWarehouses();
        },
        error: (error: Error) => console.error('Error deleting warehouse:', error)
      });
    } else {
      dialogRef.close();
    }
  }
}
