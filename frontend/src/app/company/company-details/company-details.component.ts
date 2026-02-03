import { Component, OnInit, ChangeDetectorRef, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { Company } from '../../models/company.model';
import { CompanyService } from '../../services/company.service';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MaterialModule } from '../../infrastructure/material/material-module';
import * as L from 'leaflet';
import { DenyCompanyDialogComponent } from '../deny-company-dialog/deny-company-dialog.component';
import {AuthService} from '../../services/auth.service';
import {SecureImagePipe} from '../../auth/secure-image-pipe';
import {HttpClient} from '@angular/common/http';

@Component({
  selector: 'app-company-details',
  standalone: true,
  templateUrl: './company-details.component.html',
  styleUrls: ['./company-details.component.scss'],
  imports: [MaterialModule, SecureImagePipe]
})
export class CompanyDetailsComponent implements OnInit, AfterViewInit, OnDestroy {
  @ViewChild('mapContainer', { static: false }) mapContainer!: ElementRef<HTMLDivElement>;
  company: Company | null = null;
  companyId = 0;
  private map?: L.Map;
  private marker: L.Marker | null = null;
  currentUserRole = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private companyService: CompanyService,
    private cdr: ChangeDetectorRef,
    public dialog: MatDialog,
    private snackBar: MatSnackBar,
    private authService: AuthService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    try {
      this.currentUserRole = this.authService.getRole() || '';
    } catch {
      this.currentUserRole = '';
    }
    this.route.params.subscribe(params => {
      this.companyId = +params['id'];
      this.loadCompany(this.companyId);
    });
  }

  ngAfterViewInit(): void {
    // map will be initialized once company data is loaded
  }

  private loadCompany(id: number): void {
    this.companyService.getCompanyById(id).subscribe({
      next: (c) => {
        this.company = c;
        this.cdr.detectChanges();
        // init or update map if view is ready
        setTimeout(() => this.initMapIfNeeded(), 0);
      },
      error: (err) =>{
        console.error('Error fetching company:', err);
        if(err.status === 403){
          this.router.navigate(['/forbidden']);
        }
      }
    });
  }

  private initMapIfNeeded() {
    if (!this.mapContainer) return;
    if (!this.company) return;
    const lat = this.company.latitude;
    const lng = this.company.longitude;
    if (lat === undefined || lng === undefined || lat === null || lng === null) return;

    if (!this.map) {
      this.map = L.map(this.mapContainer.nativeElement, {
        zoomControl: true,
        attributionControl: true
      }).setView([lat, lng], 13);

      L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
      }).addTo(this.map);

      this.marker = L.marker([lat, lng], {
        icon: L.icon({
          iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
          iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
          shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
          iconSize: [25, 41],
          iconAnchor: [12, 41]
        })
      }).addTo(this.map);
    } else {
      this.map.setView([lat, lng], 13);
      if (this.marker) {
        this.marker.setLatLng([lat, lng]);
      } else {
        this.marker = L.marker([lat, lng]).addTo(this.map);
      }
    }
  }

  openProof(url: string) {

    this.http.get(url, { responseType: 'blob' }).subscribe({
      next: (blob) => {
        const newWindow = window.open('', '_blank');
        const objectUrl = URL.createObjectURL(blob);
        if (newWindow) {
          newWindow.location.href = objectUrl;
        }
      },
      error: (err) => {
        this.router.navigate(['/forbidden']);
      }
    });
  }

  isImage(url: string): boolean {
    if (!url) return false;
    const imgExt = ['.png', '.jpg', '.jpeg', '.webp', '.gif', '.bmp', '.svg'];
    const lower = url.toLowerCase();
    return imgExt.some(ext => lower.endsWith(ext));
  }

  isPdf(url: string): boolean {
    if (!url) return false;
    return url.toLowerCase().endsWith('.pdf');
  }

  getFileName(url: string): string {
    if (!url) return '';
    try {
      const u = new URL(url);
      const path = u.pathname;
      const name = path.substring(path.lastIndexOf('/') + 1);
      return decodeURIComponent(name) || url;
    } catch {
      // Fallback for relative URLs
      const parts = url.split('/');
      return parts[parts.length - 1] || url;
    }
  }

  openLocation(): void {
    if (!this.company) return;
    const lat = this.company.latitude;
    const lng = this.company.longitude;
    if (lat === undefined || lng === undefined || lat === null || lng === null) {
      this.snackBar.open('Location not available for this company', 'Close', { duration: 3000 });
      return;
    }
    const mapsUrl = `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(lat + ',' + lng)}`;
    window.open(mapsUrl, '_blank');
  }

  approveCompany(): void {
    if (!this.company) return;
    const payload = { companyId: this.company.id, approved: true };
    this.companyService.reviewCompany(payload).subscribe({
      next: () => {
        this.snackBar.open('Company approved', 'Close', { duration: 3000 });
        this.router.navigate(['/companies']);
      },
      error: (err) => {
        console.error('Error approving company', err);
        this.snackBar.open(err.error, 'Close', { duration: 3000 });
      }
    });
  }

  openDenyDialog(): void {
    if (!this.company) return;
    const dialogRef = this.dialog.open(DenyCompanyDialogComponent, {
      width: '520px',
      data: { companyName: this.company.name, companyId: this.company.id }
    });

    dialogRef.afterClosed().subscribe(result => {
      if (!result || !result.reason) return;
      const payload = { companyId: this.company!.id, approved: false, reason: result.reason };
      this.companyService.reviewCompany(payload).subscribe({
        next: () => {
          this.snackBar.open('Company denied', 'Close', { duration: 3000 });
          this.router.navigate(['/companies']);
        },
        error: (err) => {
          console.error('Error denying company', err);
          this.snackBar.open(err.error, 'Close', { duration: 3000 });
        }
      });
    });
  }

  ngOnDestroy(): void {
    try { this.map?.remove(); } catch { /* noop */ }
  }
}
