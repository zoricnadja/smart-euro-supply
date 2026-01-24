import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditSectorDialogComponent } from './edit-sector-dialog.component';

describe('EditSectorDialogComponent', () => {
  let component: EditSectorDialogComponent;
  let fixture: ComponentFixture<EditSectorDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditSectorDialogComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EditSectorDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
