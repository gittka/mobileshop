import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CartService, CartItemDto } from '../shared/cart.service';
import { CatalogService, ProductDto } from '../shared/catalog.service';
import { OrderService, OrderDto } from '../shared/order.service';
import { PaymentService } from '../shared/payment.service';
import { UserService, AddressDto } from '../shared/user.service';
import { SnackbarService } from '../shared/snackbar.service';
import { errText, formatXAF } from '../shared/http.util';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';

interface StoreGroup {
  storeId: string;
  items: CartItemDto[];
  total: number;
}

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, FormsModule, MatCardModule, MatIconModule, MatButtonModule, MatFormFieldModule, MatSelectModule, MatProgressSpinnerModule, EmptyStateComponent],
  template: `
    <div class="max-w-[1080px] mx-auto space-y-6">
      <h1 class="text-2xl md:text-3xl font-extrabold tracking-tight text-slate-900">Paiement</h1>
      <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>

      <div *ngIf="!loading() && !groups().length" class="space-y-4">
        <app-empty-state icon="shopping_cart" title="Votre panier est vide" [actionLabel]="'Voir les produits'" [actionLink]="['/catalog']"></app-empty-state>
      </div>

      <div *ngIf="!loading() && groups().length" class="grid grid-cols-1 lg:grid-cols-3 gap-6 items-start">
        <div class="lg:col-span-2 space-y-4">
          <div class="bg-white rounded-2xl border border-slate-200 shadow-sm p-5">
            <div class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-3 flex items-center gap-1.5"><mat-icon class="text-base text-indigo-600">location_on</mat-icon> Adresse de livraison</div>
            <mat-form-field appearance="outline" class="w-full">
              <mat-label>Choisir une adresse</mat-label>
              <mat-select [ngModel]="selectedAddressId" (ngModelChange)="selectedAddressId = $event">
                <mat-option *ngFor="let a of addresses()" [value]="a.id">{{ a.fullName }} — {{ a.city }}</mat-option>
              </mat-select>
            </mat-form-field>
            <div *ngIf="!addresses().length" class="text-sm text-slate-500">Aucune adresse enregistrée — la commande sera créée sans adresse.</div>
          </div>

          <div *ngFor="let g of groups()" class="bg-white rounded-2xl border border-slate-200 shadow-sm p-5">
            <div class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-3 flex items-center gap-1.5"><mat-icon class="text-base text-indigo-600">storefront</mat-icon> Boutique {{ g.storeId }}</div>
            <div *ngFor="let item of g.items" class="flex justify-between py-1.5 text-sm text-slate-700 border-b border-slate-100 last:border-0">
              <span>{{ item.productName }} × {{ item.quantity }}</span>
              <span class="font-medium">{{ formatXAF(item.lineTotal) }}</span>
            </div>
            <div class="flex justify-between font-semibold text-slate-900 mt-3 pt-3 border-t border-slate-200"><span>Sous-total</span><span>{{ formatXAF(g.total) }}</span></div>
          </div>
        </div>

        <div class="space-y-4 lg:sticky lg:top-24">
          <div class="bg-white rounded-2xl border border-slate-200 shadow-sm p-5">
            <div class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-3">Récapitulatif</div>
            <div class="flex justify-between items-baseline text-lg font-bold text-slate-900"><span>Total</span><span class="text-indigo-700">{{ formatXAF(grandTotal()) }}</span></div>
            <div class="text-xs text-amber-700 bg-amber-50 border border-amber-200 rounded-xl p-3 mt-4">Paiement simulé (démo) — aucun débit réel.</div>
            <button mat-flat-button color="primary" class="w-full h-12 mt-4 text-sm font-bold uppercase tracking-wider shadow-md" [disabled]="paying()" (click)="pay()">
              <mat-spinner *ngIf="paying()" diameter="20" class="mr-2 inline-block"></mat-spinner>
              <span *ngIf="!paying()">Payer</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  `
})
export class CheckoutComponent implements OnInit {
  private cartService = inject(CartService);
  private catalogService = inject(CatalogService);
  private orderService = inject(OrderService);
  private paymentService = inject(PaymentService);
  private userService = inject(UserService);
  private router = inject(Router);
  private snackbar = inject(SnackbarService);

  loading = signal(true);
  paying = signal(false);
  groups = signal<StoreGroup[]>([]);
  addresses = signal<AddressDto[]>([]);
  selectedAddressId?: string;
  formatXAF = formatXAF;

  ngOnInit(): void {
    this.userService.getAddresses().subscribe({ next: a => this.addresses.set(a || []), error: () => {} });
    this.cartService.getCart().subscribe({
      next: items => this.resolve(items || []),
      error: e => { this.loading.set(false); this.snackbar.error(errText(e)); }
    });
  }

  grandTotal(): number { return this.groups().reduce((s, g) => s + g.total, 0); }

  /** Cart items carry no storeId — fetch each product to learn its store + a fallback variant. */
  private async resolve(items: CartItemDto[]): Promise<void> {
    if (!items.length) { this.loading.set(false); return; }
    const pids = [...new Set(items.map(i => i.productId))];
    const meta = new Map<string, { storeId: string; variantId?: string }>();
    for (const pid of pids) {
      try {
        const p: ProductDto = await new Promise((res, rej) =>
          this.catalogService.getProduct(pid).subscribe({ next: res, error: rej }));
        const v = p.variants?.find(x => x.isDefault) || p.variants?.[0];
        meta.set(pid, { storeId: p.storeId, variantId: v?.id });
      } catch {
        meta.set(pid, { storeId: 'unknown', variantId: undefined });
      }
    }
    const byStore = new Map<string, CartItemDto[]>();
    for (const item of items) {
      const m = meta.get(item.productId)!;
      const key = item.variantId || m.variantId ? (item.variantId || m.variantId) : 'unknown';
      // group key is the store; keep the resolved variantId on the item
      (item as any).resolvedVariantId = item.variantId || m.variantId;
      const storeKey = m.storeId;
      byStore.set(storeKey, [...(byStore.get(storeKey) || []), item]);
      void key;
    }
    this.groups.set([...byStore.entries()].filter(([sid]) => sid !== 'unknown')
      .map(([storeId, its]) => ({ storeId, items: its, total: its.reduce((s, i) => s + i.lineTotal, 0) })));
    this.loading.set(false);
  }

  pay(): void {
    this.paying.set(true);
    this.orderService.createOrder({
      storeId: this.groups()[0].storeId,
      items: this.flattenItems(this.groups()[0])
    }).pipe().subscribe({
      next: () => this.processNextOrder(1),
      error: e => { this.paying.set(false); this.snackbar.error(errText(e, 'Erreur à la création de la commande.')); }
    });
  }

  private flattenItems(g: StoreGroup) {
    return g.items.map(i => ({ productId: i.productId, variantId: (i as any).resolvedVariantId || i.variantId, quantity: i.quantity }));
  }

  private processNextOrder(idx: number): void {
    const g = this.groups()[idx];
    if (!g) { this.paying.set(false); this.router.navigate(['/orders']); return; }
    const shipping = this.selectedAddressId;
    this.orderService.createOrder({ storeId: g.storeId, items: this.flattenItems(g), shippingAddressId: shipping }).subscribe({
      next: (order: OrderDto) => {
        // simulated payment for this store's order (DEMO ONLY)
        this.paymentService.createPayment({ storeId: g.storeId, orders: [{ orderId: order.id }], amount: g.total }).subscribe({
          next: p => this.paymentService.simulateComplete(p.id, 'CARD').subscribe({
            next: () => this.processNextOrder(idx + 1),
            error: () => this.processNextOrder(idx + 1)
          }),
          error: () => this.processNextOrder(idx + 1)
        });
      },
      error: e => { this.paying.set(false); this.snackbar.error(errText(e)); }
    });
  }
}
