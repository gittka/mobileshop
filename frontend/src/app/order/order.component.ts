import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { OrderService, OrderDto } from '../shared/order.service';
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
    <div class="max-w-[900px] mx-auto space-y-6">
      <h1 class="text-2xl md:text-3xl font-extrabold tracking-tight text-slate-900">Mes commandes</h1>
      <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
      <div class="space-y-3" *ngIf="!loading()">
        <div *ngFor="let o of orders()" [routerLink]="['/orders', o.id]" class="bg-white rounded-2xl border border-slate-200 shadow-sm hover:shadow-lg transition-all duration-300 p-5 cursor-pointer flex flex-wrap items-center justify-between gap-3">
          <div>
            <div class="font-semibold text-slate-900">Commande #{{ o.id.slice(0,8) }}</div>
            <div class="text-sm text-slate-500 mt-0.5">{{ o.createdAt | date:'medium' }} · {{ o.items.length }} article{{ o.items.length > 1 ? 's' : '' }}</div>
          </div>
          <div class="text-right">
            <span [class]="'badge badge-' + o.status.toLowerCase()">{{ statusLabel(o.status) }}</span>
            <div class="font-bold text-indigo-700 mt-1">{{ formatXAF(o.totalAmount, o.currency) }}</div>
          </div>
        </div>
        <app-empty-state *ngIf="!orders().length" icon="shopping_bag" title="Aucune commande" [actionLabel]="'Acheter'" [actionLink]="['/catalog']"></app-empty-state>
      </div>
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
    <div *ngIf="!loading() && order()" class="max-w-[900px] mx-auto space-y-6">
      <div class="flex flex-wrap items-center justify-between gap-3">
        <h1 class="text-2xl md:text-3xl font-extrabold tracking-tight text-slate-900">Commande #{{ order()!.id.slice(0,8) }}</h1>
        <span [class]="'badge badge-' + order()!.status.toLowerCase()">{{ statusLabel(order()!.status) }}</span>
      </div>

      <div class="flex items-center gap-1 sm:gap-2 px-1" *ngIf="['PENDING','CONFIRMED','SHIPPED','DELIVERED'].includes(order()!.status)">
        <ng-container *ngFor="let step of steps; let i = index">
          <div class="flex flex-col items-center flex-1">
            <div class="w-9 h-9 rounded-full flex items-center justify-center text-white text-sm font-bold shadow-sm"
                 [class.bg-indigo-600]="i <= current()" [class.bg-slate-300]="i > current()">{{ i <= current() ? '✓' : i+1 }}</div>
            <span class="text-xs mt-1.5 font-medium" [class.text-indigo-700]="i <= current()" [class.text-slate-400]="i > current()">{{ step }}</span>
            <div class="flex-1 h-0.5 mt-2 rounded" [class.bg-indigo-600]="i < current()" [class.bg-slate-200]="i >= current()" *ngIf="i < steps.length - 1"></div>
          </div>
        </ng-container>
      </div>

      <div class="bg-white rounded-2xl border border-slate-200 shadow-sm p-5">
        <div class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-3">Articles</div>
        <div *ngFor="let item of order()!.items" class="flex justify-between py-2 text-sm text-slate-700 border-b border-slate-100 last:border-0">
          <span>{{ item.productName }} × {{ item.quantity }}</span>
          <span class="font-medium">{{ formatXAF(item.priceAtPurchase) }}</span>
        </div>
        <div class="flex justify-between font-bold text-slate-900 border-t border-slate-200 mt-2 pt-3"><span>Total</span><span class="text-indigo-700">{{ formatXAF(order()!.totalAmount, order()!.currency) }}</span></div>
      </div>

      <div class="flex flex-wrap gap-2.5">
        <button mat-stroked-button color="warn" *ngIf="order()!.status==='PENDING'" (click)="cancel()">Annuler la commande</button>
        <button mat-flat-button color="primary" *ngIf="order()!.status==='DELIVERED'" (click)="review()"><mat-icon>star</mat-icon> Évaluer</button>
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
    this.router.navigate(['/review', o.items[0].productId], { queryParams: { orderId: o.id, storeId: o.storeId } });
  }
}
