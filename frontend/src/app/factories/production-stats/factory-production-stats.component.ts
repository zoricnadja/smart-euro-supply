import {
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  OnDestroy,
  OnInit,
  ViewChild,
  inject,
  signal,
} from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormControl, FormGroup } from '@angular/forms';
import { Subscription } from 'rxjs';
import Chart from 'chart.js/auto';

import { ProductService } from '../../services/product.service';
import { ProductionPoint } from '../../models/product.model';

type PeriodValue = '7d' | '30d' | '90d' | '180d' | '365d' | 'custom';

@Component({
  selector: 'app-factory-production-stats',
  standalone: false,
  templateUrl: './factory-production-stats.component.html',
  styleUrls: ['./factory-production-stats.component.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FactoryProductionStatsComponent implements OnInit, OnDestroy {
  @ViewChild('productionChart') private readonly chartCanvas!: ElementRef<HTMLCanvasElement>;

  private readonly productService = inject(ProductService);
  private readonly route = inject(ActivatedRoute);

  private chart?: Chart;
  private readonly subs = new Subscription();

  factoryId = signal(0);
  productId = signal(0);

  periods = [
    { value: '7d' as const, label: 'Last 7 days' },
    { value: '30d' as const, label: 'Last 30 days' },
    { value: '90d' as const, label: 'Last 3 months' },
    { value: '180d' as const, label: 'Last 6 months' },
    { value: '365d' as const, label: 'Last 12 months' },
    { value: 'custom' as const, label: 'Custom range' },
  ];

  periodControl = new FormControl<PeriodValue>('7d', { nonNullable: true });

  range = new FormGroup({
    start: new FormControl<Date | null>(null),
    end: new FormControl<Date | null>(null),
  });

  rangeError = signal<string | null>(null);
  isRangeValid = signal(false);

  ngOnInit(): void {
    this.subs.add(this.range.valueChanges.subscribe(() => this.validateRange()));

    this.subs.add(
      this.route.params.subscribe((params) => {
        this.factoryId.set(Number(params['id']));
        this.productId.set(Number(params['productId']));
        this.validateRange();
        this.applyPeriod();
      })
    );

    this.subs.add(
      this.periodControl.valueChanges.subscribe((p) => {
        if (p !== 'custom') this.applyPeriod();
        else this.validateRange();
      })
    );
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
    this.chart?.destroy();
  }

  validateRange(): boolean {
    const start = this.range.controls.start.value;
    const end = this.range.controls.end.value;

    if (!start || !end) {
      this.rangeError.set('Please select both start and end date.');
      this.isRangeValid.set(false);
      return false;
    }

    const startAt = new Date(start.getFullYear(), start.getMonth(), start.getDate(), 0, 0, 0);
    const endAt = new Date(end.getFullYear(), end.getMonth(), end.getDate(), 23, 59, 59);

    if (startAt > endAt) {
      this.rangeError.set('Start date must be before or equal to end date.');
      this.isRangeValid.set(false);
      return false;
    }

    const msPerDay = 1000 * 60 * 60 * 24;
    const diffDays = Math.floor((endAt.getTime() - startAt.getTime()) / msPerDay) + 1;

    if (diffDays > 365) {
      this.rangeError.set('Maximum allowed range is one year.');
      this.isRangeValid.set(false);
      return false;
    }

    this.rangeError.set(null);
    this.isRangeValid.set(true);
    return true;
  }

  applyPeriod(): void {
    const factoryId = this.factoryId();
    const productId = this.productId();
    if (!factoryId || !productId) return;

    const selected = this.periodControl.value;

    let from = new Date();
    let to = new Date();

    if (selected === 'custom') {
      if (!this.validateRange()) return;

      const start = this.range.controls.start.value!;
      const end = this.range.controls.end.value!;

      from = new Date(start.getFullYear(), start.getMonth(), start.getDate(), 0, 0, 0);
      to = new Date(end.getFullYear(), end.getMonth(), end.getDate(), 23, 59, 59);
    } else {
      const days = parseInt(selected, 10);
      from.setDate(to.getDate() - days);
    }

    this.productService
      .getProductionData(factoryId, productId, from.toISOString(), to.toISOString())
      .subscribe((data: ProductionPoint[]) => this.updateChart(data));
  }

  private updateChart(data: ProductionPoint[]): void {
    const labels = data.map((p) => new Date(p.time).toLocaleString('en-GB'));

    const values = data.map((p) => p.value);

    this.chart?.destroy();

    this.chart = new Chart(this.chartCanvas.nativeElement, {
      type: 'line',
      data: {
        labels,
        datasets: [
          {
            label: 'Production quantity',
            data: values,
            borderColor: '#3f51b5',
            backgroundColor: 'rgba(63, 81, 181, 0.1)',
            fill: true,
            tension: 0.3,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: true, position: 'top' } },
        scales: {
          y: {
            beginAtZero: true,
          },
        },
      },
    });
  }
}
