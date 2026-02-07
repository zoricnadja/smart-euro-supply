import { ComponentFixture, TestBed } from '@angular/core/testing';
import { VehicleDetailsComponent } from './vehicle-details.component';
import { of } from 'rxjs';
import { VehicleService } from '../../services/vehicle.service';

describe('VehicleDetailsComponent', () => {
  let component: VehicleDetailsComponent;
  let fixture: ComponentFixture<VehicleDetailsComponent>;
  let mockVehicleService: jasmine.SpyObj<VehicleService>;

  beforeEach(async () => {
    mockVehicleService = jasmine.createSpyObj('VehicleService', ['getVehicleById', 'deleteVehicle']);

    await TestBed.configureTestingModule({
      imports: [VehicleDetailsComponent],
      providers: [
        { provide: VehicleService, useValue: mockVehicleService }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(VehicleDetailsComponent);
    component = fixture.componentInstance;
  });

  it('should create and load vehicle', () => {
    mockVehicleService.getVehicleById.and.returnValue(of({ id: 1, licensePlate: 'ABC-123', weightLimit: 1000, modelId: 1, modelName: 'M', brandId: 1, brandName: 'B', imageUrls: [] } as any));
    fixture.detectChanges();
    expect(component).toBeTruthy();
    expect(mockVehicleService.getVehicleById).toHaveBeenCalled();
  });
});
