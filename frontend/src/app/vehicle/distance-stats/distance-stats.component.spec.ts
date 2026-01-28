import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DistanceStatsComponent } from './distance-stats.component';

describe('DistanceStatsComponent', () => {
  let component: DistanceStatsComponent;
  let fixture: ComponentFixture<DistanceStatsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DistanceStatsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DistanceStatsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
