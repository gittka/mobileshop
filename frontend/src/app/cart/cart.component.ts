import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CartService, CartItemDto } from '../shared/cart.service';
import { SnackbarService } from '../shared/snackbar.service';
import { errText, formatXAF } from '../shared/http.util';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatIconModule, MatButtonModule, MatProgressSpinnerModule, EmptyStateComponent],
  template: `
    <div class="max-w-[900px] mx-auto space-y-6">
      <div class="flex items-baseline gap-3">
        <h1 class="text-2xl md:text-3xl font-extrabold tracking-tight text-slate-900">Mon panier</h1>
        <span class="text-sm text-slate-500" *ngIf="items().length">{{ items().length }} article{{ items().length > 1 ? 's' : '' }}</span>
      </div>
      <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
      <div *ngIf="!loading()">
        <div class="space-y-3" *ngIf="items().length; else empty">
          <div *ngFor="let item of items()" class="bg-white rounded-2xl border border-slate-200 shadow-sm p-4 sm:p-5 flex flex-wrap items-center gap-x-4 gap-y-3">
            <div class="flex-1 min-w-[160px]">
              <div class="font-semibold text-slate-900">{{ item.productName }}</div>
              <div class="text-sm text-slate-500 mt-0.5">{{ formatXAF(item.unitPrice) }} / unité</div>
            </div>
            <div class="inline-flex items-center bg-slate-50 border border-slate-200 rounded-xl">
              <button mat-icon-button (click)="dec(item)" class="rounded-l-xl"><mat-icon class="text-slate-500">remove</mat-icon></button>
              <input type="number" min="1" [ngModel]="item.quantity" (ngModelChange)="setQty(item, +$event)" class="w-14 text-center bg-transparent border-l border-r border-slate-200 focus:outline-none py-1.5">
              <button mat-icon-button (click)="inc(item)" class="rounded-r-xl"><mat-icon class="text-slate-500">add</mat-icon></button>
            </div>
            <div class="font-bold text-indigo-700 w-28 text-right">{{ formatXAF(item.lineTotal) }}</div>
            <button mat-icon-button (click)="remove(item)" class="text-rose-500 hover:bg-rose-50"><mat-icon>delete</mat-icon></button>
          </div>
        </div>
        <ng-template #empty><app-empty-state icon="shopping_cart" title="Votre panier est vide" [actionLabel]="'Voir les produits'" [actionLink]="['/catalog']"></app-empty-state></ng-template>

        <div *ngIf="items().length" class="bg-white rounded-2xl border border-slate-200 shadow-sm p-5 sm:p-6 max-w-sm ml-auto">
          <div class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-3">Récapitulatif</div>
          <div class="flex justify-between items-baseline text-lg font-bold text-slate-900 mb-4"><span>Total</span><span class="text-indigo-700">{{ formatXAF(subtotal()) }}</span></div>
          <button mat-flat-button color="primary" class="w-full h-12 text-sm font-bold uppercase tracking-wider shadow-md" [routerLink]="['/checkout']">Passer la commande</button>
        </div>
      </div>
    </div>
  `
})
export class CartComponent implements OnInit {
  private cartService = inject(CartService);
  private snackbar = inject(SnackbarService);
  loading = signal(true);
  items = signal<CartItemDto[]>([]);
  formatXAF = formatXAF;

  ngOnInit(): void { this.load(); }
  load(): void {
    this.loading.set(true);
    this.cartService.getCart().subscribe({
      next: arr => { this.items.set(arr || []); this.loading.set(false); },
      error: e => { this.loading.set(false); this.snackbar.error(errText(e)); }
    });
  }
  subtotal(): number { return this.items().reduce((s, i) => s + i.lineTotal, 0); }
  inc(item: CartItemDto): void { this.setQty(item, item.quantity + 1); }
  dec(item: CartItemDto): void { this.setQty(item, Math.max(1, item.quantity - 1)); }
  setQty(item: CartItemDto, qty: number): void {
    this.cartService.updateQuantity(item.id, qty).subscribe({
      next: () => this.items.update(arr => arr.map(i => i.id === item.id ? { ...i, quantity: qty, lineTotal: qty * i.unitPrice } : i)),
      error: e => this.snackbar.error(errText(e))
    });
  }
  remove(item: CartItemDto): void {
    this.cartService.remove(item.id).subscribe({ next: () => this.items.update(arr => arr.filter(i => i.id !== item.id)), error: e => this.snackbar.error(errText(e)) });
  }
}
