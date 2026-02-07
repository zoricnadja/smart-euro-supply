import { Pipe, PipeTransform } from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {DomSanitizer, SafeUrl} from '@angular/platform-browser';
import {catchError, map, Observable, of} from 'rxjs';

@Pipe({
  name: 'secureImage',
  standalone: true
})
export class SecureImagePipe implements PipeTransform {

  constructor(private http: HttpClient, private sanitizer: DomSanitizer) {}

  transform(url: string): Observable<SafeUrl> {
    return this.http.get(url, { responseType: 'blob' }).pipe(
      map(val => {
        return this.sanitizer.bypassSecurityTrustUrl(URL.createObjectURL(val));
      }),
      catchError(err => {
        console.error(err);
        return of();
      })
    );
  }

}
