import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateSectorDialogComponent } from './create-sector-dialog.component';

describe('CreateSectorDialogComponent', () => {
  let component: CreateSectorDialogComponent;
  let fixture: ComponentFixture<CreateSectorDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CreateSectorDialogComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CreateSectorDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
