import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Warehouse } from '../../models/warehouse.model';
import { WarehouseService } from '../../services/warehouse.service';
@Component({
  selector: 'app-warehouse-details.component',
  standalone: false,
  templateUrl: './warehouse-details.component.html',
  styleUrl: './warehouse-details.component.scss',
})
export class WarehouseDetailsComponent implements OnInit {
  warehouse?: Warehouse;
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private warehouseService: WarehouseService
  ) {}

  ngOnInit(): void {
    const id : number = Number(this.route.snapshot.paramMap.get('id'));
    console.log('Warehouse ID:', id);
    if (id) {
      this.warehouseService.getWarehouseById(id).subscribe({
        next: (data) => {
          this.warehouse = data;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }
}
