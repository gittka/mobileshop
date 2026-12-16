import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CartService, CartItemDto } from '../shared/cart.service';
import { SnackbarService } from '../shared/snackbar.service';
import { errText, formatXAF } from '../shared/http.util';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatCardModule, MatIconModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatProgressSpinnerModule, EmptyStateComponent],
  template: `
    <h1 class="text-2xl font-bold mb-4">Mon panier</h1>
    <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
    <div *ngIf="!loading()">
      <div class="space-y-3" *ngIf="items().length; else empty">
        <mat-card *ngFor="let item of items()" class="p-4 flex items-center gap-4">
          <div class="flex-1">
            <div class="font-semibold">{{ item.productName }}</div>
            <div class="text-sm text-gray-500">{{ formatXAF(item.unitPrice) }}</div>
          </div>
          <div class="flex items-center gap-2">
            <button mat-icon-button (click)="dec(item)"><mat-icon>remove</mat-icon></button>
            <input type="number" min="1" [ngModel]="item.quantity" (ngModelChange)="setQty(item, +$event)" class="w-16 border rounded px-2 py-1 text-center">
            <button mat-icon-button (click)="inc(item)"><mat-icon>add</mat-icon></button>
          </div>
          <div class="font-medium w-32 text-right">{{ formatXAF(item.lineTotal) }}</div>
          <button mat-icon-button (click)="remove(item)" class="text-red-500"><mat-icon>delete</mat-icon></button>
        </mat-card>
      </div>
      <ng-template #empty><app-empty-state icon="shopping_cart" title="Votre panier est vide" [actionLabel]="'Voir les produits'" [actionLink]="['/catalog']"></app-empty-state></ng-template>

      <mat-card *ngIf="items().length" class="p-4 mt-4 max-w-sm ml-auto">
        <div class="flex justify-between text-lg font-bold mb-2"><span>Total</span><span>{{ formatXAF(subtotal()) }}</span></div>
        <button mat-flat-button color="primary" class="w-full mt-2" [routerLink]="['/checkout']">Passer la commande</button>
      </mat-card>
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
