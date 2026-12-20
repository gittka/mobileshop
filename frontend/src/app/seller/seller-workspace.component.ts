import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../shared/auth.service';
import { SellerNavService } from './seller-nav.service';
import { SellerOverviewSection } from './ui/seller-overview.component';
import { SellerStoresSection } from './ui/seller-stores.component';
import { SellerProductsSection } from './ui/seller-products.component';
import { SellerOrdersSection } from './ui/seller-orders.component';
import { SellerMessagesSection } from './ui/seller-messages.component';

export interface SellerTabItem {
  id: 'overview' | 'stores' | 'products' | 'orders' | 'messages';
  label: string;
  icon: string;
  description: string;
}

@Component({
  selector: 'app-seller-workspace',
  standalone: true,
  imports: [
    CommonModule,
    MatIconModule,
    MatButtonModule,
    SellerOverviewSection,
    SellerStoresSection,
    SellerProductsSection,
    SellerOrdersSection,
    SellerMessagesSection
  ],
  template: `
    <div class="h-screen flex flex-col lg:flex-row overflow-hidden bg-slate-50">

      <!-- ===== MOBILE TOP NAVIGATION (hidden on lg) ===== -->
      <nav class="lg:hidden z-50 bg-white border-b border-slate-200 shadow-sm flex-shrink-0 px-4 py-2.5 overflow-x-auto whitespace-nowrap">
        <div class="flex gap-2">
          <button *ngFor="let t of tabs"
                  (click)="nav.navigate(t.id)"
                  [class]="tab() === t.id ? 'bg-indigo-600 text-white' : 'bg-slate-100 text-slate-600'"
                  class="px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap transition shadow-sm">
            <mat-icon class="text-xs mr-1 align-middle">{{ t.icon }}</mat-icon> {{ t.label }}
          </button>
        </div>
      </nav>

      <!-- ===== DESKTOP SIDEBAR (hidden below lg) ===== -->
      <aside class="hidden lg:flex lg:w-64 lg:flex-col bg-white border-r border-slate-200 flex-shrink-0 z-20">
        <div class="p-4 flex items-center gap-2 border-b border-slate-100">
          <div class="bg-indigo-600 rounded-lg p-1.5 flex items-center justify-center">
            <mat-icon class="text-white text-xl">storefront</mat-icon>
          </div>
          <span class="font-bold text-slate-800 text-sm tracking-tight">Vendeur</span>
        </div>
        <nav class="p-3 space-y-1">
          <button *ngFor="let t of tabs"
                  (click)="nav.navigate(t.id)"
                  [class]="tab() === t.id ? 'bg-indigo-50 text-indigo-700 border-indigo-200' : 'text-slate-600 hover:bg-slate-50'"
                  class="w-full flex items-center gap-3 px-3 py-2 rounded-xl text-sm font-medium border border-transparent transition">
            <mat-icon class="text-lg">{{ t.icon }}</mat-icon> {{ t.label }}
          </button>
        </nav>
        <div class="mt-auto p-3 border-t border-slate-100">
          <button mat-button color="warn" class="w-full flex items-center gap-2 px-3 py-2 text-xs font-medium text-rose-600 hover:bg-rose-50 rounded-xl transition" (click)="auth.logout()">
            <mat-icon class="text-sm">logout</mat-icon> Déconnexion
          </button>
        </div>
      </aside>

      <!-- ===== MAIN CONTENT ===== -->
      <main class="flex-1 flex flex-col overflow-hidden relative z-10">
        <!-- App bar -->
        <header class="bg-white border-b border-slate-200 px-6 py-4 flex items-center justify-between shrink-0">
          <div>
            <h1 class="text-lg font-bold text-slate-900">{{ currentTab().label }}</h1>
            <p class="text-xs text-slate-500 mt-0.5">{{ currentTab().description }}</p>
          </div>
          <div class="flex items-center gap-3">
            <span class="w-8 h-8 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-700 text-xs font-bold">
              {{ userInitials() }}
            </span>
          </div>
        </header>

        <!-- Scrollable content -->
        <div class="flex-1 overflow-y-auto p-6 lg:p-8">
          <ng-container [ngSwitch]="tab()">
            <app-seller-overview *ngSwitchCase="'overview'"></app-seller-overview>
            <app-seller-stores *ngSwitchCase="'stores'"></app-seller-stores>
            <app-seller-products *ngSwitchCase="'products'"></app-seller-products>
            <app-seller-orders *ngSwitchCase="'orders'"></app-seller-orders>
            <app-seller-messages *ngSwitchCase="'messages'"></app-seller-messages>
          </ng-container>
        </div>
      </main>
    </div>
  `
})
export class SellerWorkspaceComponent {
  auth = inject(AuthService);
  nav = inject(SellerNavService);

  readonly tab = this.nav.tab;

  tabs: SellerTabItem[] = [
    { id: 'overview', label: 'Tableau de bord', icon: 'dashboard', description: 'KPIs, commandes récentes et alertes de stock' },
    { id: 'stores', label: 'Boutiques', icon: 'storefront', description: 'Gérez vos boutiques et leurs informations' },
    { id: 'products', label: 'Produits', icon: 'inventory_2', description: 'Catalogue, prix et stock de vos articles' },
    { id: 'orders', label: 'Commandes', icon: 'receipt_long', description: "Suivez et faites avancer les commandes clients" },
    { id: 'messages', label: 'Messages', icon: 'chat', description: 'Discutez avec vos clients' }
  ];

  currentTab(): SellerTabItem {
    return this.tabs.find(t => t.id === this.tab()) || this.tabs[0];
  }

  userInitials(): string {
    const user = this.auth.getUser();
    if (!user) return '?';
    const f = user.firstName?.charAt(0) ?? '';
    const l = user.lastName?.charAt(0) ?? '';
    return (f + l).toUpperCase() || user.email.charAt(0).toUpperCase();
  }
}
