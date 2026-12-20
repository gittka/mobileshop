import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { StoreService, StoreDto } from '../../shared/store.service';
import { CatalogService, ProductDto } from '../../shared/catalog.service';
import { OrderService, OrderDto } from '../../shared/order.service';
import { MessagingService, ConversationDto } from '../../shared/messaging.service';
import { formatXAF } from '../../shared/http.util';
import { SellerNavService } from '../seller-nav.service';

export interface DashboardKpis {
  totalRevenue: number;
  ordersCount: number;
  pendingOrdersCount: number;
  activeProductsCount: number;
  lowStockProductsCount: number;
  totalStoresCount: number;
  activeStoresCount: number;
  unreadMessagesCount: number;
}

@Component({
  selector: 'app-seller-overview',
  standalone: true,
  imports: [
    CommonModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule
  ],
  template: `
    <div class="space-y-6">
      <!-- Loading State -->
      <div *ngIf="loading" class="flex flex-col items-center justify-center py-16">
        <mat-spinner diameter="40"></mat-spinner>
        <p class="text-sm text-slate-500 mt-3 font-medium">Chargement des données du tableau de bord...</p>
      </div>

      <ng-container *ngIf="!loading">
        <!-- Quick Action Bar -->
        <div class="bg-white rounded-xl border border-slate-200 p-4 shadow-xs flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 class="text-base font-semibold text-slate-800">Aperçu de votre activité</h2>
            <p class="text-xs text-slate-500">Mises à jour calculées en temps réel d'après vos boutiques et commandes</p>
          </div>
          <div class="flex items-center gap-2">
            <button mat-flat-button color="primary" (click)="nav.navigate('products')" class="text-xs">
              <mat-icon class="mr-1">add</mat-icon> Ajouter un produit
            </button>
            <button mat-stroked-button (click)="nav.navigate('stores')" class="text-xs">
              <mat-icon class="mr-1">add_business</mat-icon> Nouvelle boutique
            </button>
          </div>
        </div>

        <!-- KPI Grid -->
        <div class="flex flex-wrap gap-4">
          <!-- Total Revenue -->
          <div class="bg-white rounded-xl p-4 border border-slate-200 shadow-xs flex flex-col justify-between w-full sm:w-[calc(50%-0.5rem)] lg:w-[calc(25%-0.75rem)]">
            <div class="flex items-center justify-between">
              <span class="text-xs font-semibold uppercase tracking-wider text-slate-500">Chiffre d'affaires</span>
              <div class="w-8 h-8 rounded-lg bg-emerald-50 text-emerald-600 flex items-center justify-center">
                <mat-icon class="text-lg">payments</mat-icon>
              </div>
            </div>
            <div class="mt-3">
              <div class="text-xl font-bold text-slate-900">{{ formatXAF(kpis.totalRevenue) }}</div>
              <p class="text-xs text-slate-500 mt-0.5">Sur l'ensemble de vos commandes</p>
            </div>
          </div>

          <!-- Total Orders -->
          <div class="bg-white rounded-xl p-4 border border-slate-200 shadow-xs flex flex-col justify-between">
            <div class="flex items-center justify-between">
              <span class="text-xs font-semibold uppercase tracking-wider text-slate-500">Commandes</span>
              <div class="w-8 h-8 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center">
                <mat-icon class="text-lg">shopping_bag</mat-icon>
              </div>
            </div>
            <div class="mt-3">
              <div class="flex items-baseline gap-2">
                <span class="text-xl font-bold text-slate-900">{{ kpis.ordersCount }}</span>
                <span *ngIf="kpis.pendingOrdersCount > 0" class="text-xs font-semibold text-amber-700 bg-amber-50 px-2 py-0.5 rounded-full border border-amber-200">
                  {{ kpis.pendingOrdersCount }} à traiter
                </span>
              </div>
              <p class="text-xs text-slate-500 mt-0.5">Global sur vos boutiques</p>
            </div>
          </div>

          <!-- Active Products -->
          <div class="bg-white rounded-xl p-4 border border-slate-200 shadow-xs flex flex-col justify-between">
            <div class="flex items-center justify-between">
              <span class="text-xs font-semibold uppercase tracking-wider text-slate-500">Produits en vente</span>
              <div class="w-8 h-8 rounded-lg bg-blue-50 text-blue-600 flex items-center justify-center">
                <mat-icon class="text-lg">inventory_2</mat-icon>
              </div>
            </div>
            <div class="mt-3">
              <div class="flex items-baseline gap-2">
                <span class="text-xl font-bold text-slate-900">{{ kpis.activeProductsCount }}</span>
                <span *ngIf="kpis.lowStockProductsCount > 0" class="text-xs font-semibold text-rose-700 bg-rose-50 px-2 py-0.5 rounded-full border border-rose-200">
                  {{ kpis.lowStockProductsCount }} stock bas
                </span>
              </div>
              <p class="text-xs text-slate-500 mt-0.5">Catalogue actif</p>
            </div>
          </div>

          <!-- Active Stores / Messages -->
          <div class="bg-white rounded-xl p-4 border border-slate-200 shadow-xs flex flex-col justify-between">
            <div class="flex items-center justify-between">
              <span class="text-xs font-semibold uppercase tracking-wider text-slate-500">Boutiques & Support</span>
              <div class="w-8 h-8 rounded-lg bg-purple-50 text-purple-600 flex items-center justify-center">
                <mat-icon class="text-lg">storefront</mat-icon>
              </div>
            </div>
            <div class="mt-3">
              <div class="flex items-baseline gap-2">
                <span class="text-xl font-bold text-slate-900">{{ kpis.activeStoresCount }}/{{ kpis.totalStoresCount }}</span>
                <span *ngIf="kpis.unreadMessagesCount > 0" class="text-xs font-semibold text-indigo-700 bg-indigo-50 px-2 py-0.5 rounded-full border border-indigo-200">
                  {{ kpis.unreadMessagesCount }} non lus
                </span>
              </div>
              <p class="text-xs text-slate-500 mt-0.5">Boutiques actives / Total</p>
            </div>
          </div>
        </div>

        <!-- Middle Section: Recent Orders & Stock Alerts -->
        <div class="flex flex-wrap gap-6 items-start">
          <!-- Recent Orders (2 cols) -->
          <div class="w-full lg:w-[calc(66.666%-0.5rem)] bg-white rounded-xl border border-slate-200 shadow-xs overflow-hidden">
            <div class="px-5 py-4 border-b border-slate-100 flex items-center justify-between">
              <div class="flex items-center gap-2">
                <mat-icon class="text-slate-500 text-lg">receipt_long</mat-icon>
                <h3 class="font-semibold text-slate-800 text-sm">Commandes récentes</h3>
              </div>
              <button mat-button class="text-xs text-indigo-600 font-medium" (click)="nav.navigate('orders')">
                Voir toutes ({{ recentOrders().length }})
              </button>
            </div>

            <div class="divide-y divide-slate-100">
              <div *ngFor="let o of recentOrders().slice(0, 5)" class="p-4 hover:bg-slate-50/80 transition flex items-center justify-between text-xs gap-3">
                <div>
                  <div class="font-semibold text-slate-900">Commande #{{ o.id.slice(0, 8) }}</div>
                  <div class="text-slate-500 text-[11px] mt-0.5">
                    {{ o.items.length }} article(s) · {{ o.createdAt | date:'short' }}
                  </div>
                </div>
                <div class="flex items-center gap-3">
                  <span [class]="'badge badge-' + o.status.toLowerCase()">{{ o.status }}</span>
                  <div class="font-bold text-slate-900 text-right min-w-[80px]">
                    {{ formatXAF(o.totalAmount, o.currency) }}
                  </div>
                </div>
              </div>

              <div *ngIf="recentOrders().length === 0" class="py-8 text-center text-slate-400 text-xs">
                Aucune commande enregistrée pour le moment.
              </div>
            </div>
          </div>

          <!-- Stock Alerts & Store Status (1 col) -->
          <div class="w-full lg:w-[calc(33.334%-0.5rem)] space-y-6">
            <!-- Stores overview box -->
            <div class="bg-white rounded-xl border border-slate-200 shadow-xs p-4">
              <div class="flex items-center justify-between mb-3 border-b border-slate-100 pb-2">
                <span class="text-xs font-semibold text-slate-800 uppercase tracking-wider">Vos boutiques</span>
                <button mat-button color="primary" class="text-xs font-medium" (click)="nav.navigate('stores')">Gérer</button>
              </div>

              <div class="space-y-2">
                <div *ngFor="let s of stores().slice(0, 4)" class="flex items-center justify-between text-xs py-1 border-b border-slate-50 last:border-0">
                  <div class="truncate max-w-[160px]">
                    <span class="font-medium text-slate-800">{{ s.name }}</span>
                    <span *ngIf="s.city" class="text-[10px] text-slate-400 block">{{ s.city }}</span>
                  </div>
                  <span [class]="'badge badge-' + (s.status || 'pending').toLowerCase()">
                    {{ s.status || 'PENDING' }}
                  </span>
                </div>
                <div *ngIf="stores().length === 0" class="text-xs text-slate-400 py-2">
                  Aucune boutique créée.
                </div>
              </div>
            </div>

            <!-- Urgent actions box -->
            <div class="bg-indigo-900 text-white rounded-xl p-4 shadow-xs relative overflow-hidden">
              <div class="relative z-10">
                <div class="flex items-center gap-2 mb-2">
                  <mat-icon class="text-amber-400 text-lg">bolt</mat-icon>
                  <h4 class="font-semibold text-xs uppercase tracking-wider">Conseil Ergonomie Vendeur</h4>
                </div>
                <p class="text-xs text-indigo-100 leading-relaxed">
                  Gardez des titres précis, des prix clairs et validez vos commandes dès réception pour améliorer votre score de vendeur.
                </p>
                <div class="mt-4 flex gap-2">
                  <button mat-flat-button color="accent" class="text-xs font-semibold" (click)="nav.navigate('orders')">
                    Traiter les commandes
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </ng-container>
    </div>
  `
})
export class SellerOverviewSection implements OnInit {
  private storeService = inject(StoreService);
  private catalogService = inject(CatalogService);
  private orderService = inject(OrderService);
  private messagingService = inject(MessagingService);
  nav = inject(SellerNavService);

  loading = true;
  formatXAF = formatXAF;

  stores = signal<StoreDto[]>([]);
  products = signal<ProductDto[]>([]);
  recentOrders = signal<OrderDto[]>([]);
  conversations = signal<ConversationDto[]>([]);

  kpis: DashboardKpis = {
    totalRevenue: 0,
    ordersCount: 0,
    pendingOrdersCount: 0,
    activeProductsCount: 0,
    lowStockProductsCount: 0,
    totalStoresCount: 0,
    activeStoresCount: 0,
    unreadMessagesCount: 0
  };

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;

    // Load stores, products, orders, conversations in parallel
    let completedCount = 0;
    const checkDone = () => {
      completedCount++;
      if (completedCount >= 4) {
        this.computeKpis();
        this.loading = false;
      }
    };

    this.storeService.myStores().subscribe({
      next: pg => { this.stores.set(pg.content || []); checkDone(); },
      error: e => { checkDone(); }
    });

    this.catalogService.myProducts().subscribe({
      next: pg => { this.products.set(pg.content || []); checkDone(); },
      error: e => { checkDone(); }
    });

    this.orderService.sellerOrders().subscribe({
      next: arr => { this.recentOrders.set(arr || []); checkDone(); },
      error: e => { checkDone(); }
    });

    this.messagingService.sellerConversations().subscribe({
      next: arr => { this.conversations.set(arr || []); checkDone(); },
      error: e => { checkDone(); }
    });
  }

  private computeKpis(): void {
    const storesList = this.stores();
    const productsList = this.products();
    const ordersList = this.recentOrders();
    const convsList = this.conversations();

    const totalRev = ordersList
      .filter(o => o.status !== 'CANCELLED')
      .reduce((sum, o) => sum + (o.totalAmount || 0), 0);

    const pendingOrders = ordersList.filter(o => o.status === 'PENDING').length;
    const activeProducts = productsList.filter(p => !p.status || p.status === 'ACTIVE').length;

    // low stock calculation using trackInventory and totalStock or variants
    const lowStock = productsList.filter(p => {
      if (!p.trackInventory) return false;
      if (p.totalStock !== undefined && p.totalStock !== null) return p.totalStock <= 5;
      return false;
    }).length;

    const activeStores = storesList.filter(s => s.status === 'ACTIVE').length;
    const unreadMsgs = convsList.reduce((sum, c) => sum + (c.unreadCount || 0), 0);

    this.kpis = {
      totalRevenue: totalRev,
      ordersCount: ordersList.length,
      pendingOrdersCount: pendingOrders,
      activeProductsCount: activeProducts,
      lowStockProductsCount: lowStock,
      totalStoresCount: storesList.length,
      activeStoresCount: activeStores,
      unreadMessagesCount: unreadMsgs
    };
  }
}
