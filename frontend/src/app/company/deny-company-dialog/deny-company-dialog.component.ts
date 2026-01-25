import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MaterialModule } from '../../infrastructure/material/material-module';

@Component({
  selector: 'app-deny-company-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, MaterialModule],
  templateUrl: './deny-company-dialog.component.html',
  styleUrls: ['./deny-company-dialog.component.scss']
})
export class DenyCompanyDialogComponent {
  form: FormGroup;

  constructor(
    private fb: FormBuilder,
    public dialogRef: MatDialogRef<DenyCompanyDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { companyName: string, companyId: number }
  ) {
    this.form = this.fb.group({ reason: ['', [Validators.required, Validators.minLength(5)]] });
  }

  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close({ reason: this.form.value.reason });
  }

  cancel() {
    this.dialogRef.close(null);
  }
}
