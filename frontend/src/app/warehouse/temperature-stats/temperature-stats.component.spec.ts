import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TemperatureStatsComponent } from './temperature-stats.component';

describe('TemperatureStatsComponent', () => {
  let component: TemperatureStatsComponent;
  let fixture: ComponentFixture<TemperatureStatsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TemperatureStatsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TemperatureStatsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
