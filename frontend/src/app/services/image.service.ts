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

    if (this.isBase64String(imageData)) {
      const detectedMimeType = this.detectImageTypeFromBase64(imageData);
      const dataUrl = this.formatBase64ToDataUrl(imageData, detectedMimeType);
      return {
        dataUrl,
        mimeType: detectedMimeType,
        isValid: this.supportedMimeTypes.includes(detectedMimeType)
      };
    }

    return {
      dataUrl: imageData,
      mimeType: 'image/jpeg',
      isValid: true
    };
  }

  private isBase64String(str: string): boolean {
    try {
      const base64Regex = /^[A-Za-z0-9+/]*={0,2}$/;
      return base64Regex.test(str) && str.length % 4 === 0 && str.length > 0;
    } catch (e) {
      console.warn('Error validating base64 string:', e);
      return false;
    }
  }

  private formatBase64ToDataUrl(base64Data: string, mimeType = 'image/jpeg'): string {
    const base64String = base64Data.replace(/^data:image\/[a-z]+;base64,/, '');
    return `data:${mimeType};base64,${base64String}`;
  }

  private detectImageTypeFromBase64(base64String: string): string {
    const cleanBase64 = base64String.replace(/^data:image\/[a-z]+;base64,/, '');

    try {
      const binaryString = atob(cleanBase64.substring(0, 50));
      const bytes = new Uint8Array(binaryString.length);
      for (let i = 0; i < binaryString.length; i++) {
        bytes[i] = binaryString.charCodeAt(i);
      }

      if (bytes[0] === 0xFF && bytes[1] === 0xD8 && bytes[2] === 0xFF) {
        return 'image/jpeg';
      }
      else if (bytes[0] === 0x89 && bytes[1] === 0x50 && bytes[2] === 0x4E && bytes[3] === 0x47) {
        return 'image/png';
      }
      else if (bytes[0] === 0x47 && bytes[1] === 0x49 && bytes[2] === 0x46) {
        return 'image/gif';
      }
      else if (bytes[0] === 0x52 && bytes[1] === 0x49 && bytes[2] === 0x46 && bytes[3] === 0x46) {
        return 'image/webp';
      }
    } catch (e) {
      console.warn('Could not detect image type from Base64, defaulting to JPEG:', e);
    }

    return 'image/jpeg';
  }

  private extractMimeTypeFromDataUrl(dataUrl: string): string | null {
    const match = dataUrl.match(/^data:([^;]+);base64,/);
    return match ? match[1] : null;
  }

  extractBase64FromDataUrl(dataUrl: string): string {
    if (dataUrl.includes(',')) {
      return dataUrl.split(',')[1];
    }
    return dataUrl;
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