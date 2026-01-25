import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import {Router, RouterLink} from '@angular/router';
import { CompanyService } from '../../services/company.service';
import { Page } from '../../models/page.model';
import { MaterialModule } from '../../infrastructure/material/material-module';
import { Company } from '../../models/company.model';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-companies',
  standalone: true,
  templateUrl: '../companies/companies.component.html',
  styleUrls: ['../companies/companies.component.scss'],
  imports: [MaterialModule, RouterLink]
})
export class CompaniesComponent implements OnInit {
  currentUserRole = '';
  companies: Company[] = [];

  pageSize = 5;
  currentPage = 0;
  totalPages = 0;
  totalItems = 0;

  constructor(
    private router: Router,
    private companyService: CompanyService,
    private cdr: ChangeDetectorRef,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    try {
      this.currentUserRole = this.authService.getRole() || '';
    } catch {
      this.currentUserRole = '';
    }
    this.loadCompanies();
  }

  private loadCompanies(): void {
    if(this.currentUserRole === 'SUPER_MANAGER' || this.currentUserRole === 'MANAGER') {
      this.companyService.getPendingCompanies(this.currentPage, this.pageSize).subscribe({
        next: (page: Page<Company>) => {
          this.companies = page.content as Company[];
          this.totalItems = page.totalElements;
          this.totalPages = page.totalPages;
          this.cdr.detectChanges();
        },
        error: (err) => console.error('Error loading requests', err)
      });
    } else {
      this.companyService.getAllCompanies(this.currentPage, this.pageSize).subscribe({
        next: (page: Page<Company>) => {
          this.companies = page.content as Company[];
          this.totalItems = page.totalElements;
          this.totalPages = page.totalPages;
          this.cdr.detectChanges();
        },
        error: (err) => console.error('Error loading requests', err)
      });
    }


  }

  viewDetails(id: number) {
    this.router.navigate(['/companies', id]);
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadCompanies();
    }
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadCompanies();
    }
  }
}
