import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Factory } from '../../models/factory.model';
import { FactoryService } from '../../services/factory.service';
import { MatDialog } from '@angular/material/dialog';
import { firstValueFrom } from 'rxjs';
import {
  ConfirmDialogComponent,
  ConfirmDialogData,
} from '../../shared/confirm-dialog.component/confirm-dialog.component';
import { ImageUploadDialogComponent } from '../../shared/image-upload-dialog/image-upload-dialog.component';
import { MatSnackBar } from '@angular/material/snack-bar';
import { FactoryBasicInfoDialogComponent } from '../basic-info-dialog/factory-basic-info-dialog.component';

@Component({
  selector: 'app-factory-details',
  standalone: false,
  templateUrl: './factory-details.component.html',
  styleUrls: ['./factory-details.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FactoryDetailsComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly factoryService = inject(FactoryService);
  private readonly dialog = inject(MatDialog);
  private readonly snackBar = inject(MatSnackBar);

  factory = signal<Factory | null>(null);
  factoryId = signal<number | null>(null);

  constructor() {
    this.route.paramMap.subscribe((params) => {
      const id = Number(params.get('id'));
      if (!Number.isFinite(id)) return;

      this.factoryId.set(id);
      this.loadFactory(id);
    });
  }

  private loadFactory(id: number): void {
    this.factoryService.getFactoryById(id).subscribe({
      next: (f) => this.factory.set(f),
      error: (e) => console.error('Error loading factory:', e),
    });
  }

  openImageDialog(): void {
    const f = this.factory();
    if (!f?.id) return;

    const dialogRef = this.dialog.open(ImageUploadDialogComponent, {
      width: '700px',
      panelClass: 'image-upload-dialog',
      data: {
        imageUrls: f.imageUrls || [],
        warehouseId: f.id, // reuse dialog contract
      },
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (!result) return;

      const { newFiles = [], deletedUrls = [] } = result;
      if (newFiles.length === 0 && deletedUrls.length === 0) return;

      this.uploadImages(newFiles, deletedUrls);
    });
  }

  uploadImages(newFiles: File[], deletedUrls: string[]): void {
    const id = this.factoryId();
    if (!id) return;

    const formData = new FormData();
    newFiles.forEach((file) => formData.append('newImages', file));
    formData.append('imagesToDelete', new Blob([JSON.stringify(deletedUrls)], { type: 'application/json' }));

    this.factoryService.updateFactoryImages(id, formData).subscribe({
      next: (factory) => this.factory.set(factory),
      error: (error) => {
        console.error('Error updating images:', error);
        this.snackBar.open('Error updating images. Please try again later.');
      },
    });
  }

  openBasicInfoDialog(): void {
    const dialogRef = this.dialog.open(FactoryBasicInfoDialogComponent, {
      width: '700px',
      data: this.factory(),
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (!result) return;

      result.imageUrls = this.factory()!.imageUrls;
      this.factory.set(result);
    });
  }

  async deleteFactory(): Promise<void> {
    const f = this.factory();
    if (!f?.id) return;

    const data: ConfirmDialogData = {
      title: 'Delete item',
      message: `Are you sure you want to delete factory - ${f.name}? This action cannot be undone.`,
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

    this.factoryService.deleteFactory(f.id).subscribe({
      next: () => this.router.navigate(['/factories']),
      error: (error) => console.error('Error deleting factory:', error),
    });
  }
}
