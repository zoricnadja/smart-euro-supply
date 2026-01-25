import { ComponentFixture, TestBed } from '@angular/core/testing';
import { VehiclesComponent } from './vehicles.component';
import { of } from 'rxjs';
import { VehicleService } from '../../services/vehicle.service';
import { Page } from '../../models/page.model';

describe('VehiclesComponent', () => {
  let component: VehiclesComponent;
  let fixture: ComponentFixture<VehiclesComponent>;
  let mockVehicleService: jasmine.SpyObj<VehicleService>;

  beforeEach(async () => {
    mockVehicleService = jasmine.createSpyObj('VehicleService', ['getVehicles', 'getVehicleBrands', 'getVehicleModels', 'deleteVehicle']);

    await TestBed.configureTestingModule({
      imports: [VehiclesComponent],
      providers: [
        { provide: VehicleService, useValue: mockVehicleService }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(VehiclesComponent);
    component = fixture.componentInstance;
  });

  it('should create and load vehicles', () => {
    const page: Page<any> = { content: [], totalElements: 0, totalPages: 0 } as any;
    mockVehicleService.getVehicles.and.returnValue(of(page));
    mockVehicleService.getVehicleBrands.and.returnValue(of([]));
    fixture.detectChanges();
    expect(component).toBeTruthy();
    expect(mockVehicleService.getVehicles).toHaveBeenCalled();
  });
});
