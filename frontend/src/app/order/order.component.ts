import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { OrderService, OrderDto } from '../shared/order.service';
import { ReviewService } from '../shared/review.service';
import { MessagingService } from '../shared/messaging.service';
import { SnackbarService } from '../shared/snackbar.service';
import { errText, formatXAF } from '../shared/http.util';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';

const STEPS = ['PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED'];

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, EmptyStateComponent],
  template: `
    <h1 class="text-2xl font-bold mb-4">Mes commandes</h1>
    <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
    <div class="space-y-3" *ngIf="!loading()">
      <mat-card *ngFor="let o of orders()" [routerLink]="['/orders', o.id]" class="p-4 cursor-pointer hover:shadow-md">
        <div class="flex items-center justify-between">
          <div>
            <div class="font-semibold">Commande #{{ o.id.slice(0,8) }}</div>
            <div class="text-sm text-gray-500">{{ o.createdAt | date:'medium' }} · {{ o.items.length }} article(s)</div>
          </div>
          <div class="text-right">
            <span [class]="'badge badge-' + o.status.toLowerCase()">{{ statusLabel(o.status) }}</span>
            <div class="font-bold text-indigo-700">{{ formatXAF(o.totalAmount, o.currency) }}</div>
          </div>
        </div>
      </mat-card>
      <app-empty-state *ngIf="!orders().length" icon="shopping_bag" title="Aucune commande" [actionLabel]="'Acheter'" [actionLink]="['/catalog']"></app-empty-state>
    </div>
  `
})
export class OrderListComponent implements OnInit {
  private orderService = inject(OrderService);
  loading = signal(true);
  orders = signal<OrderDto[]>([]);
  formatXAF = formatXAF;
  ngOnInit(): void {
    this.orderService.myOrders().subscribe({
      next: arr => { this.orders.set(arr || []); this.loading.set(false); },
      error: e => { this.loading.set(false); /* toast handled by interceptor */ }
    });
  }
  statusLabel(s: string): string {
    return ({ PENDING:'En attente', CONFIRMED:'Confirmée', SHIPPED:'Expédiée', DELIVERED:'Livrée', CANCELLED:'Annulée' } as any)[s] || s;
  }
}

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule],
  template: `
    <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
    <div *ngIf="!loading() && order()" class="space-y-4">
      <div class="flex items-center justify-between">
        <h1 class="text-2xl font-bold">Commande #{{ order()!.id.slice(0,8) }}</h1>
        <span [class]="'badge badge-' + order()!.status.toLowerCase()">{{ statusLabel(order()!.status) }}</span>
      </div>

      <div class="flex items-center gap-1" *ngIf="['PENDING','CONFIRMED','SHIPPED','DELIVERED'].includes(order()!.status)">
        <ng-container *ngFor="let step of steps; let i = index">
          <div class="flex flex-col items-center">
            <div class="w-8 h-8 rounded-full flex items-center justify-center text-white"
                 [class.bg-indigo-600]="i <= current()" [class.bg-gray-300]="i > current()">{{ i <= current() ? '✓' : i+1 }}</div>
            <span class="text-xs mt-1">{{ step }}</span>
          </div>
          <div class="flex-1 h-1" [class.bg-indigo-600]="i < current()" [class.bg-gray-200]="i >= current()"></div>
        </ng-container>
      </div>

      <mat-card class="p-4">
        <div *ngFor="let item of order()!.items" class="flex justify-between py-1 text-sm">
          <span>{{ item.productName }} × {{ item.quantity }}</span>
          <span>{{ formatXAF(item.priceAtPurchase) }}</span>
        </div>
        <div class="flex justify-between font-bold border-t mt-2 pt-2"><span>Total</span><span>{{ formatXAF(order()!.totalAmount, order()!.currency) }}</span></div>
      </mat-card>

      <div class="flex flex-wrap gap-2">
        <button mat-stroked-button color="warn" *ngIf="order()!.status==='PENDING'" (click)="cancel()">Annuler</button>
        <button mat-stroked-button *ngIf="order()!.status==='DELIVERED'" (click)="review()"><mat-icon>star</mat-icon> Évaluer</button>
        <a mat-stroked-button routerLink="/messaging" [queryParams]="{ storeId: order()!.storeId, orderId: order()!.id }"><mat-icon>chat</mat-icon> Contacter le vendeur</a>
      </div>
    </div>
  `
})
export class OrderDetailComponent implements OnInit {
  private orderService = inject(OrderService);
  private messagingService = inject(MessagingService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snackbar = inject(SnackbarService);

  order = signal<OrderDto | null>(null);
  loading = signal(true);
  formatXAF = formatXAF;
  steps = STEPS;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('orderId');
    if (!id) { this.loading.set(false); return; }
    this.orderService.getOrder(id).subscribe({
      next: o => { this.order.set(o); this.loading.set(false); },
      error: e => { this.loading.set(false); this.snackbar.error(errText(e)); }
    });
  }

  current(): number { return Math.max(0, STEPS.indexOf(this.order()?.status || '')); }
  statusLabel(s: string): string {
    return ({ PENDING:'En attente', CONFIRMED:'Confirmée', SHIPPED:'Expédiée', DELIVERED:'Livrée', CANCELLED:'Annulée' } as any)[s] || s;
  }
  cancel(): void {
    const o = this.order(); if (!o) return;
    this.orderService.cancelOrder(o.id).subscribe({
      next: up => this.order.set(up),
      error: e => this.snackbar.error(errText(e, 'Annulation impossible'))
    });
  }
  review(): void {
    const o = this.order(); if (!o) return;
    this.router.navigate(['/reviews/product/' + o.items[0].productId], { queryParams: { orderId: o.id, storeId: o.storeId } });
  }
}
