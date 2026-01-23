import { Component, OnInit, signal, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { Warehouse, Sector } from '../../models/warehouse.model';
import { WarehouseService } from '../../services/warehouse.service';
import { FormBuilder, FormGroup } from '@angular/forms';
import { ImageUploadDialogComponent } from '../../shared/image-upload-dialog/image-upload-dialog.component';
import { MatSnackBar } from '@angular/material/snack-bar';
import { BasicInfoDialogComponent } from '../basic-info-dialog/basic-info-dialog.component';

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

  editingSectorIndex: number | null = null;
  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private warehouseService: WarehouseService,
    private cdr: ChangeDetectorRef,
    public dialog: MatDialog,
    private snackBar: MatSnackBar,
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

openImageDialog(): void {
  const dialogRef = this.dialog.open(ImageUploadDialogComponent, {
    width: '700px',
     panelClass: 'image-upload-dialog',
    data: {
      imageUrls: this.warehouse?.imageUrls || [],
      warehouseId: this.warehouse?.id
    }
  });

  dialogRef.afterClosed().subscribe(result => {
    if (!result) return;
    const { newFiles = [], deletedUrls = [] } = result;
    if (newFiles.length === 0 && deletedUrls.length === 0) {
      return;
    }
    this.uploadImages(newFiles, deletedUrls);
    });
}

uploadImages(newFiles: File[], deletedUrls: string[]): void {
  const formData = new FormData();
  newFiles.forEach(file => {
    formData.append('newImages', file);
  });
  formData.append(
    'imagesToDelete',
    new Blob([JSON.stringify(deletedUrls)], { type: 'application/json' })
  );

  this.warehouseService.updateWarehouseImages(this.warehouseId, formData)
    .subscribe({
      next: (warehouse) => {
        this.warehouse = warehouse;
        this.cdr.detectChanges();
      },
      error: (error) => {
        console.error('Error updating images:', error);
        this.snackBar.open("Error updating images. Please try again later.")
      }
    });
}

  openBasicInfoDialog(): void {
    const dialogRef = this.dialog.open(BasicInfoDialogComponent, {
      width: '700px',
      data: this.warehouse,
    });

    dialogRef.afterClosed().subscribe(result => {
      if (!result) return;
      this.warehouse = result;
      this.cdr.detectChanges();      
    });
  }

  // // ==================== ADD SECTOR DIALOG ====================

  // openAddSectorDialog(): void {
  //   this.addSectorForm = this.fb.group({
  //     name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
  //     description: ['', [Validators.required]],
  //     lastMeasuredTemperature: [null as number | null, [Validators.required]],
  //     temperatureSetpoint: [null as number | null, [Validators.required]],
  //   });

  //   this.currentDialogRef = this.dialog.open(this.addSectorDialog, {
  //     width: '600px',
  //     disableClose: false
  //   });

  //   this.currentDialogRef.afterClosed().subscribe(() => {
  //     this.addSectorForm.reset();
  //   });
  // }

  // saveNewSector(): void {
  //   if (this.addSectorForm.invalid) {
  //     console.log("Form is invalid", this.addSectorForm.value);
  //     console.log("Form errors:", this.addSectorForm.errors);
  //     Object.keys(this.addSectorForm.controls).forEach(key => {
  //       const control = this.addSectorForm.get(key);
  //       console.log(`${key}:`, control?.value, control?.errors);
  //     });
  //     return;
  //   }

  //   const formValue = this.addSectorForm.getRawValue();
  //   const newSector = {
  //     name: formValue.name,
  //     description: formValue.description,
  //     lastMeasuredTemperature: formValue.lastMeasuredTemperature,
  //     temperatureSetpoint: formValue.temperatureSetpoint,
  //   };

  //   this.warehouseService.addSector(newSector, this.warehouse?.id!).subscribe({
  //     next: (warehouse) => {
  //       this.warehouse = warehouse;
  //       this.currentDialogRef?.close();
  //     },
  //     error: (error) => console.error('Error adding sector:', error)
  //   });
  // }

  // // ==================== EDIT SECTOR DIALOG ====================

  // openEditSectorDialog(index: number): void {
  //   this.editingSectorIndex = index;
  //   this.editedSector = { ...this.warehouse!.sectors[index] };

  //   this.currentDialogRef = this.dialog.open(this.editSectorDialog, {
  //     width: '600px',
  //     disableClose: false
  //   });

  //   this.currentDialogRef.afterClosed().subscribe(() => {
  //     this.editingSectorIndex = null;
  //     this.editedSector = {
  //       name: '',
  //       description: '',
  //       lastMeasuredTemperature: 0,
  //       temperatureSetpoint: 0
  //     };
  //   });
  // }

  // saveSector(): void {
  //   if (!this.warehouse?.id || this.editingSectorIndex === null) return;

  //   this.warehouseService.updateSector(this.editedSector, this.warehouse.id).subscribe({
  //     next: (sector) => {
  //       if (this.warehouse) {
  //         this.warehouse.sectors = this.warehouse.sectors.map(s => 
  //           s.id === sector.id ? sector : s
  //         );
  //       }
  //       this.currentDialogRef?.close();
  //     },
  //     error: (error) => console.error('Error updating sector:', error)
  //   });
  // }

  // ==================== SECTOR DELETION ====================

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