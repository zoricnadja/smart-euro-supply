import { Component, OnInit, signal, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { Warehouse, Sector, SectorStatus } from '../../models/warehouse.model';
import { WarehouseService } from '../../services/warehouse.service';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { ImageUploadDialogComponent } from '../../shared/image-upload-dialog/image-upload-dialog.component';
import { MatSnackBar } from '@angular/material/snack-bar';
import { BasicInfoDialogComponent } from '../basic-info-dialog/basic-info-dialog.component';
import { CreateSectorDialogComponent } from '../create-sector-dialog/create-sector-dialog.component';
import { EditSectorDialogComponent } from '../edit-sector-dialog/edit-sector-dialog.component';
import { firstValueFrom } from 'rxjs';
import { ConfirmDialogData, ConfirmDialogComponent } from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { MaterialModule } from '../../infrastructure/material/material-module';

interface ImagePreview {
  url: string;
  file?: File;
}

@Component({
  selector: 'app-warehouse-details',
  standalone: true,
  templateUrl: './warehouse-details.component.html',
  styleUrls: ['./warehouse-details.component.scss'],
  imports: [MaterialModule, ReactiveFormsModule, FormsModule, RouterLink],
})
export class WarehouseDetailsComponent implements OnInit {
  warehouse: Warehouse | null = null;
  warehouseId: number = 0;
  sectorStatuses: SectorStatus[] = [];
  
  editingSectorIndex: number | null = null;
  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private warehouseService: WarehouseService,
    private cdr: ChangeDetectorRef,
    public dialog: MatDialog,
    private snackBar: MatSnackBar,
    private sectorService: WarehouseService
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
        if (data.sectors.length > 0) {
          for (const sector of data.sectors) {
            this.loadSectorStatus(sector.id!);
          }
        }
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
      result.imageUrls = this.warehouse!.imageUrls
      this.warehouse = result;
      this.cdr.detectChanges();      
    });
  }

  openAddSectorDialog(): void {
   const dialogRef = this.dialog.open(CreateSectorDialogComponent, {
      width: '700px',
      data: this.warehouseId,
    });

    dialogRef.afterClosed().subscribe(result => {
      if (!result) return;
      result.imageUrls = this.warehouse!.imageUrls
      this.warehouse = result;
      this.cdr.detectChanges();      
    });
  }


  openEditSectorDialog(index: number): void {
    const sector = this.warehouse!.sectors[index];
    const dialogRef = this.dialog.open(EditSectorDialogComponent, {
      width: '700px',
      data: {
        warehouseId: this.warehouseId,
        sector: sector
      }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (!result) return;
      this.warehouse = result; 
      this.cdr.detectChanges()
    });
  }

  private loadSectorStatus(id: number): void {
    this.sectorService.getSectorStatusById(id).subscribe({
      next: (v) => {
        this.sectorStatuses[id] = v;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Error fetching sector status:', err)
    });
  }

  async deleteSector(index: number): Promise<void> {
    if (!this.warehouse?.id) return;

    const sector = this.warehouse.sectors[index];
    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: 'Are you sure you want to delete sector - ' + sector.name + '? This action cannot be undone.',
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
      this.warehouseService.deleteSector(sector.id!, this.warehouse.id).subscribe({
        next: (warehouse) => {
          warehouse.imageUrls = this.warehouse!.imageUrls
          this.warehouse = warehouse;
          this.cdr.detectChanges()
        },
        error: (error) => console.error('Error deleting sector:', error)
      });
    } else {
      dialogRef.close();
    }
  }

  async deleteWarehouse(): Promise<void> {
    if (!this.warehouse?.id) return;
    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: 'Are you sure you want to delete warehouse - ' + this.warehouse.name + '? This action cannot be undone.',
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
      this.warehouseService.deleteWarehouse(this.warehouse.id).subscribe({
        next: () => {
          this.router.navigate(['/warehouses']);
        },
        error: (error) => console.error('Error deleting warehouse:', error)
      });
    }
  }
}