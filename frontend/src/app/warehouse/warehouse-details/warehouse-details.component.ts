import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Warehouse } from '../../models/warehouse.model';
import { WarehouseService } from '../../services/warehouse.service';
@Component({
  selector: 'app-warehouse-details.component',
  standalone: false,
  templateUrl: './warehouse-details.component.html',
  styleUrls: ['./warehouse-details.component.scss']
})
export class WarehouseDetailsComponent implements OnInit {
  warehouse?: Warehouse;
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private warehouseService: WarehouseService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const id : number = Number(this.route.snapshot.paramMap.get('id'));
    console.log('Warehouse ID:', id);
    if (id) {
      this.warehouseService.getWarehouseById(id).subscribe({
        next: (data) => {
          this.warehouse = data;
          this.loading = false;
          this.cdr.detectChanges();
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  deleteWarehouse(): void {
  // Implementacija za brisanje skladišta
  }

  editImages(): void {
    // Otvori modal/formu za izmenu slika
  }

  editBasicInfo(): void {
    // Otvori modal/formu za izmenu osnovnih info
  }

  addSector(): void {
    // Otvori modal/formu za dodavanje sektora
  }

  editSector(index: number): void {
    // Otvori modal/formu za izmenu sektora
  }

  deleteSector(index: number): void {
    // Implementacija za brisanje sektora
  }
}
