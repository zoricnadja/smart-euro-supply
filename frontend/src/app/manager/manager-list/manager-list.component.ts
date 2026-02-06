import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { debounceTime, distinctUntilChanged, Subject, takeUntil } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';
import { UserService } from '../../services/user.service';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-manager-list',
  standalone: false,
  templateUrl: './manager-list.component.html',
  styleUrl: './manager-list.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ManagerListComponent {
  private readonly userService = inject(UserService);
  private readonly snackBar = inject(MatSnackBar);

  private readonly destroy$ = new Subject<void>();
  private readonly search$ = new Subject<string>();

  readonly loading = signal(false);
  readonly managers = signal<User[]>([]);
  readonly searchTerm = signal('');

  readonly filteredManagers = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    const items = this.managers();
    if (!term) return items;
    return items.filter((m) => m.username.toLowerCase().includes(term));
  });

  constructor() {
    this.search$
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntil(this.destroy$))
      .subscribe((term) => {
        this.searchTerm.set(term);
      });

    this.loadManagers();
  }

  loadManagers(): void {
    this.loading.set(true);
    this.userService.getAllManagers().subscribe({
      next: (items) => {
        this.managers.set(items ?? []);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.snackBar.open('Failed to load managers.', 'Close', { panelClass: 'error-snackbar' });
      },
    });
  }

  onSearchChange(value: string): void {
    this.search$.next(value);
  }

  clearSearch(): void {
    this.searchTerm.set('');
    this.search$.next('');
  }

  isSuspended(user: User): boolean {
    return user.status === 'SUSPENDED';
  }

  toggleSuspend(user: User): void {
    this.userService.toggleSuspend(user.id).subscribe({
      next: () => {
        this.snackBar.open(user.status === 'SUSPENDED' ? 'Manager unsuspended.' : 'Manager suspended.', 'Close', { panelClass: 'success-snackbar' });
        this.loadManagers();
      },
      error: () => {
        this.snackBar.open('Update failed.', 'Close', { panelClass: 'error-snackbar' });
      },
    });
  }
}
