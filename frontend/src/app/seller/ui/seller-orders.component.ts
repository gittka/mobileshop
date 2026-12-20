import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { OrderService, OrderDto } from '../../shared/order.service';
import { SnackbarService } from '../../shared/snackbar.service';
import { errText, formatXAF } from '../../shared/http.util';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';

export const ORDER_NEXT: Record<string, string> = { PENDING: 'CONFIRMED', CONFIRMED: 'SHIPPED', SHIPPED: 'DELIVERED' };
export const ORDER_NEXT_LABEL: Record<string, string> = { PENDING: 'Confirmer', CONFIRMED: 'Expédier', SHIPPED: 'Marquer livré' };

@Component({
  selector: 'app-seller-orders',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatFormFieldModule,
    MatSelectModule,
    EmptyStateComponent
  ],
  template: `
    <div class="space-y-5">
      <!-- Header -->
      <div class="bg-white rounded-xl border border-slate-200 shadow-xs p-4 flex items-center justify-between flex-wrap gap-3">
        <div class="flex items-center gap-2">
          <mat-icon class="text-indigo-600">receipt_long</mat-icon>
          <h3 class="font-semibold text-slate-800 text-base">Commandes à traiter</h3>
        </div>
        <mat-form-field appearance="outline" class="w-64">
          <mat-label>Filtrer par statut</mat-label>
          <mat-select [(ngModel)]="statusFilter" placeholder="Tous">
            <mat-option value="">Tous</mat-option>
            <mat-option *ngFor="let st of orderStatuses" [value]="st">{{ st }}</mat-option>
          </mat-select>
        </mat-form-field>
      </div>

      <!-- Loading -->
      <div *ngIf="loading" class="flex justify-center py-10">
        <mat-spinner diameter="36"></mat-spinner>
      </div>

      <!-- Order table -->
      <div class="bg-white rounded-xl border border-slate-200 shadow-xs overflow-hidden" *ngIf="!loading">
        <table class="min-w-full divide-y divide-slate-100 text-sm">
          <thead class="bg-slate-50 text-[10px] uppercase font-semibold tracking-wider text-slate-500">
            <tr>
              <th class="px-4 py-3 text-left">Commande</th>
              <th class="px-4 py-3 text-left">Client / Produits</th>
              <th class="px-4 py-3 text-left">Date</th>
              <th class="px-4 py-3 text-right">Total</th>
              <th class="px-4 py-3 text-center">Statut</th>
              <th class="px-4 py-3 text-center">Action</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-100">
            <tr *ngFor="let o of filteredOrders()" class="hover:bg-slate-50 transition">
              <td class="px-4 py-3">
                <div class="font-semibold text-slate-900">#{{ o.id.slice(0, 8) }}</div>
                <div class="text-xs text-slate-500 mt-0.5">{{ o.storeId }}</div>
              </td>
              <td class="px-4 py-3">
                <div class="font-medium text-slate-900 text-sm">{{ o.customerId }}</div>
                <div class="text-xs text-slate-400 mt-0.5 leading-tight">
                  {{ itemsSummary(o) }}
                </div>
              </td>
              <td class="px-4 py-3 text-slate-600 text-sm">{{ o.createdAt | date:'short' }}</td>
              <td class="px-4 py-3 text-right font-semibold text-slate-900">{{ formatXAF(o.totalAmount, o.currency) }}</td>
              <td class="px-4 py-3 text-center">
                <span [class]="'badge badge-' + o.status.toLowerCase()">{{ o.status }}</span>
              </td>
              <td class="px-4 py-3 text-center">
                <button mat-flat-button color="primary" class="text-xs px-3 py-1.5"
                        [disabled]="busy === o.id || !ORDER_NEXT[o.status]"
                        (click)="advance(o)">
                  <mat-spinner *ngIf="busy === o.id" diameter="16" class="mr-1 inline-block"></mat-spinner>
                  {{ ORDER_NEXT[o.status] ? ORDER_NEXT_LABEL[o.status] : 'Terminée' }}
                </button>
              </td>
            </tr>

            <tr *ngIf="filteredOrders().length === 0" class="text-center py-8">
              <td class="text-slate-400 text-xs" [attr.colspan]="6">Aucune commande correspondant aux filtres.</td>
            </tr>
          </tbody>
        </table>

        <div *ngIf="orders().length === 0" class="p-8 flex items-center justify-center">
          <app-empty-state icon="receipt_long" title="Aucune commande"
                           description="Les commandes passées par vos clients apparaîtront ici.">
          </app-empty-state>
        </div>
      </div>
    </div>
  `
})
export class SellerOrdersSection implements OnInit {
  private orderService = inject(OrderService);
  private snackbar = inject(SnackbarService);

  loading = false;
  busy?: string;
  orders = signal<OrderDto[]>([]);
  statusFilter = '';

  ORDER_NEXT = ORDER_NEXT;
  ORDER_NEXT_LABEL = ORDER_NEXT_LABEL;
  formatXAF = formatXAF;

  orderStatuses = ['PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'];

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading = true;
    this.orderService.sellerOrders().subscribe({
      next: arr => { this.orders.set(arr || []); this.loading = false; },
      error: e => { this.loading = false; this.snackbar.error(errText(e)); }
    });
  }

  filteredOrders(): OrderDto[] {
    const res = this.orders();
    if (!this.statusFilter) return res;
    return res.filter(o => o.status === this.statusFilter);
  }

  itemsSummary(o: OrderDto): string {
    return o.items.map(i => `${i.productName} ×${i.quantity}`).join(', ');
  }

  advance(o: OrderDto): void {
    const target = ORDER_NEXT[o.status]; if (!target) return;
    this.busy = o.id;
    this.orderService.updateSellerOrderStatus(o.id, target).subscribe({
      next: up => { this.busy = undefined; this.orders.update(all => all.map(x => x.id === up.id ? up : x)); this.snackbar.success('Commande ' + target.toLowerCase()); },
      error: e => { this.busy = undefined; this.snackbar.error(errText(e, 'Mise à jour impossible.')); }
    });
  }
}
