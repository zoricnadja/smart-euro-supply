import { Injectable } from '@angular/core';

export interface ImageProcessingResult {
  dataUrl: string;
  mimeType: string;
  isValid: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class ImageService {

  private readonly supportedMimeTypes = [
    'image/jpeg',
    'image/png',
    'image/gif',
  ];

  validateImageFile(file: File, maxSizeInBytes = 5 * 1024 * 1024): { isValid: boolean; error?: string } {
    if (!file.type.match(/^image\/(jpeg|png|gif)$/)) {
      return { isValid: false, error: 'Invalid file type. Please select a valid image file (JPEG, PNG, GIF).' };
    }

    if (file.size > maxSizeInBytes) {
      const maxSizeMB = maxSizeInBytes / (1024 * 1024);
      return { isValid: false, error: `File is too large. Maximum size is ${maxSizeMB}MB.` };
    }

    return { isValid: true };
  }

  processImageData(imageData: string): ImageProcessingResult {
    if (!imageData) {
      return { dataUrl: '', mimeType: '', isValid: false };
    }

    if (imageData.startsWith('data:image/')) {
      const mimeType = this.extractMimeTypeFromDataUrl(imageData);
      return {
        dataUrl: imageData,
        mimeType: mimeType || 'image/jpeg',
        isValid: this.supportedMimeTypes.includes(mimeType || 'image/jpeg')
      };
    }

    return {
      dataUrl: imageData,
      mimeType: 'image/jpeg',
      isValid: true
    };
  }

  private extractMimeTypeFromDataUrl(dataUrl: string): string | null {
    const match = dataUrl.match(/^data:([^;]+);base64,/);
    return match ? match[1] : null;
  }

  fileToDataUrl(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = (e) => {
        resolve(e.target?.result as string);
      };
      reader.onerror = () => {
        reject(new Error('Failed to read file'));
      };
      reader.readAsDataURL(file);
    });
  }

  processMultipleImages(imageDataArray: string[]): ImageProcessingResult[] {
    return imageDataArray.map(imageData => this.processImageData(imageData));
  }
}