import {Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {WarehouseService} from '../../services/warehouse.service';
import Chart from 'chart.js/auto';
import {FormControl, FormGroup, FormsModule, ReactiveFormsModule} from '@angular/forms';
import {CommonModule} from '@angular/common';
import {ActivatedRoute} from '@angular/router';
import { MaterialModule } from '../../infrastructure/material/material-module';

@Component({
  selector: 'app-temperature-stats',
  standalone: true,
  templateUrl: './temperature-stats.component.html',
  styleUrl: './temperature-stats.component.scss',
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    MaterialModule,
  ],
})
export class TemperatureStatsComponent implements OnInit{
  @ViewChild('temperatureChart') chartCanvas!: ElementRef;
  chart: any;
  warehouseId = 0;
  sectorId = 0;

  // Options for the dropdown
  periods = [
    { value: '7d', label: 'Last 7 days' },
    { value: '30d', label: 'Last 30 days' },
    { value: '90d', label: 'Last 3 months' },
    { value: '180d', label: 'Last 6 months' },
    { value: '365d', label: 'Last 12 months' },
    { value: 'custom', label: 'Custom range' }
  ];

  selectedPeriod = '7d';
  range = new FormGroup({
    start: new FormControl<Date | null>(null),
    end: new FormControl<Date | null>(null),
  });

  rangeError: string | null = null;
  isRangeValid = false;

  constructor(private warehouseService: WarehouseService,
              private route: ActivatedRoute) {}

  ngOnInit() {
    this.range.valueChanges.subscribe(() => this.validateRange());
    this.route.params.subscribe(params => {
      this.warehouseId = +params['id'];
      this.sectorId = +params['sectorId'];
      this.validateRange();
      this.applyPeriod();
    });
  }

  validateRange() {
    const { start, end } = this.range.value as { start: Date | null; end: Date | null };

    if (!start || !end) {
      this.rangeError = 'Please select both start and end date.';
      this.isRangeValid = false;
      return this.isRangeValid;
    }

    const startAt = new Date(start.getFullYear(), start.getMonth(), start.getDate(), 0, 0, 0);
    const endAt = new Date(end.getFullYear(), end.getMonth(), end.getDate(), 23, 59, 59);

    if (startAt > endAt) {
      this.rangeError = 'Start date must be before or equal to end date.';
      this.isRangeValid = false;
      return this.isRangeValid;
    }

    const msPerDay = 1000 * 60 * 60 * 24;
    const diffDays = Math.floor((endAt.getTime() - startAt.getTime()) / msPerDay) + 1; // inclusive days

    if (diffDays > 365) {
      this.rangeError = 'Maximum allowed range is one year.';
      this.isRangeValid = false;
      return this.isRangeValid;
    }

    this.rangeError = null;
    this.isRangeValid = true;
    return this.isRangeValid;
  }

  onPeriodChange() {
    if (this.selectedPeriod !== 'custom') {
      this.applyPeriod();
    }
  }

  applyPeriod() {
    let from = new Date();
    let to = new Date();

    if (this.selectedPeriod === 'custom') {
      const { start, end } = this.range.value as { start: Date | null; end: Date | null };
      if (!start || !end) return;

      const startAt = new Date(start.getFullYear(), start.getMonth(), start.getDate(), 0, 0, 0);
      const endAt = new Date(end.getFullYear(), end.getMonth(), end.getDate(), 23, 59, 59);

      const msPerDay = 1000 * 60 * 60 * 24;
      const diffDays = Math.floor((endAt.getTime() - startAt.getTime()) / msPerDay) + 1;
      if (startAt > endAt || diffDays > 365) {
        this.validateRange();
        return;
      }

      from = startAt;
      to = endAt;
    } else {
      const days = parseInt(this.selectedPeriod);
      from.setDate(to.getDate() - days);
    }

    this.warehouseService.getSectorTemperatureData(this.sectorId, this.warehouseId, from.toISOString(), to.toISOString())
      .subscribe(data => this.updateChart(data));
  }

  updateChart(data: any[]) {
    const labels = data.map(p => new Date(p.time).toLocaleDateString('en-GB'));
    const values = data.map(p => p.value);

    if (this.chart) this.chart.destroy();

    this.chart = new Chart(this.chartCanvas.nativeElement, {
      type: 'line',
      data: {
        labels: labels,
        datasets: [{
          label: 'Temperature (°C)',
          data: values,
          borderColor: '#3f51b5',
          backgroundColor: 'rgba(63, 81, 181, 0.1)',
          fill: true,
          tension: 0.3
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: true, position: 'top' } }
      }
    });
  }
}
