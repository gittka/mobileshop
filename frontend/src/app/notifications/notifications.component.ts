import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { NotificationService, NotificationDto } from '../shared/notification.service';
import { SnackbarService } from '../shared/snackbar.service';
import { errText } from '../shared/http.util';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule],
  template: `
    <div class="space-y-4">
      <div class="flex items-center justify-between">
        <h1 class="text-2xl font-bold">Notifications</h1>
        <button mat-stroked-button (click)="markAll()" [disabled]="!items().length">Tout marquer lu</button>
      </div>
      <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
      <mat-card *ngFor="let n of items()" class="p-4" [class.bg-indigo-50]="!n.read">
        <div class="flex items-start gap-3">
          <mat-icon>{{ icon(n.type) }}</mat-icon>
          <div class="flex-1">
            <div class="font-semibold">{{ n.title }}</div>
            <div class="text-sm text-gray-600">{{ n.body }}</div>
            <div class="text-xs text-gray-400 mt-1">{{ n.createdAt | date:'medium' }}</div>
          </div>
          <button mat-icon-button *ngIf="!n.read" (click)="markOne(n.id)"><mat-icon>done</mat-icon></button>
        </div>
      </mat-card>
      <div *ngIf="!loading() && !items().length" class="text-center text-gray-500 py-10">Aucune notification</div>
    </div>
  `
})
export class NotificationsComponent implements OnInit {
  private notifService = inject(NotificationService);
  private snackbar = inject(SnackbarService);
  loading = signal(true);
  items = signal<NotificationDto[]>([]);
  ngOnInit(): void { this.load(); }
  load(): void {
    this.loading.set(true);
    this.notifService.myNotifications(0, 50).subscribe({
      next: pg => { this.items.set(pg.content); this.loading.set(false); },
      error: e => { this.loading.set(false); this.snackbar.error(errText(e)); }
    });
  }
  icon(t: string): string { return ({ order:'shopping_cart', message:'message', payment:'payments', system:'info' } as any)[t] || 'notifications'; }
  markOne(id: number): void {
    this.notifService.markAsRead(id).subscribe({ next: () => this.items.update(arr => arr.map(n => n.id === id ? { ...n, read: true } : n)), error: e => this.snackbar.error(errText(e)) });
  }
  markAll(): void {
    this.notifService.markAllRead().subscribe({ next: () => { this.items.update(arr => arr.map(n => ({ ...n, read: true }))); this.snackbar.success('Tout marqué comme lu'); }, error: e => this.snackbar.error(errText(e)) });
  }
}
