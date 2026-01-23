import { CommonModule } from '@angular/common';
import { Component, Inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MaterialModule } from '../../infrastructure/material/material-module';

export interface ImageDialogData {
  imageUrls: string[]; 
  warehouseId: number;
}

interface ImagePreview {
  preview: string;
  file: File;
}

@Component({
  selector: 'app-image-upload-dialog',
  templateUrl: './image-upload-dialog.component.html',
   imports: [
    CommonModule,
    MaterialModule,
    ReactiveFormsModule
  ],
  styleUrls: ['./image-upload-dialog.component.scss']
})
export class ImageUploadDialogComponent implements OnInit {
  existingImages: string[] = [];
  imagesToDelete: string[] = [];
  
  newImages: ImagePreview[] = [];
  
  acceptedImageTypes = 'image/jpeg,image/png,image/gif';
  maxImages = 8;
  isLoading = false;

  constructor(
    public dialogRef: MatDialogRef<ImageUploadDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: ImageDialogData,
    private cdr: ChangeDetectorRef  
  ) {}

  ngOnInit(): void {
    this.existingImages = [...(this.data.imageUrls || [])];
  }

  getTotalImageCount(): number {
    return this.existingImages.length + this.newImages.length;
  }

  get newImagePreviews(): string[] {
    return this.newImages.map(img => img.preview);
  }

  async onFilesSelected(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;

    this.isLoading = true;
    this.cdr.detectChanges(); 

    const files = Array.from(input.files);
    const currentCount = this.getTotalImageCount();
    const availableSlots = this.maxImages - currentCount;
    const filesToAdd = files.slice(0, availableSlots);

    try {
      const previews = await Promise.all(
        filesToAdd.map(file => this.createImagePreview(file))
      );

      this.newImages = [...this.newImages, ...previews];
      
      this.isLoading = false;
      this.cdr.detectChanges(); 
    } catch (error) {
      console.error('Error loading images:', error);
      this.isLoading = false;
      this.cdr.detectChanges();
    } finally {
      input.value = '';
    }
  }

  private createImagePreview(file: File): Promise<ImagePreview> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      
      reader.onload = (e) => {
        resolve({
          preview: e.target?.result as string,
          file: file
        });
      };
      
      reader.onerror = () => {
        reject(new Error(`Failed to read file: ${file.name}`));
      };
      
      reader.readAsDataURL(file);
    });
  }

  removeExistingImage(index: number): void {
    const imageUrl = this.existingImages[index];
    this.imagesToDelete.push(imageUrl);
    this.existingImages = this.existingImages.filter((_, i) => i !== index);
    this.cdr.detectChanges();
  }

  removeNewImage(index: number): void {
    this.newImages = this.newImages.filter((_, i) => i !== index);
    this.cdr.detectChanges();
  }

  onSave(): void {
    this.dialogRef.close({
      newFiles: this.newImages.map(img => img.file),
      deletedUrls: this.imagesToDelete
    });
  }

  onCancel(): void {
    this.dialogRef.close();
  }
}