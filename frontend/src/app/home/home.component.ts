import { Component, OnDestroy, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { MatIconModule } from '@angular/material/icon';
import { CatalogService, CategoryTreeDto, ProductDto } from '../shared/catalog.service';
import { StoreService, StoreDto } from '../shared/store.service';
import { ProductCardComponent } from '../shared/ui/product-card.component';
import { StoreCardComponent } from '../shared/ui/store-card.component';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';

/** Homepage: hero + search, popular categories, top stores, product rails. */
@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    CommonModule, RouterLink, FormsModule, MatIconModule,
    ProductCardComponent, StoreCardComponent, EmptyStateComponent
  ],
  template: `
    <div class="space-y-12 max-w-[1280px] mx-auto pb-16">
      <!-- Hero -->
      <section class="rounded-3xl overflow-hidden flex flex-col justify-center p-8 sm:p-12 lg:p-16 text-white bg-gradient-to-br from-indigo-700 via-slate-800 to-slate-900 shadow-xl relative">
        <div class="absolute inset-0 bg-[radial-gradient(ellipse_at_top_right,_var(--tw-gradient-stops))] from-indigo-500/20 via-transparent to-transparent pointer-events-none"></div>
        <div class="relative z-10 max-w-2xl">
          <span class="inline-block px-3 py-1 mb-4 text-xs font-semibold tracking-widest uppercase bg-indigo-500/30 text-indigo-200 rounded-full border border-indigo-400/20">
            Plateforme Multi-Boutiques
          </span>
          <h1 class="text-3xl sm:text-4xl lg:text-5xl font-extrabold tracking-tight leading-tight">
            Découvrez l'excellence locale et indépendante
          </h1>
          <p class="mt-4 text-base sm:text-lg text-slate-300">
            Explorez des milliers de produits uniques issus des meilleurs créateurs et commerçants de votre région.
          </p>
          <div class="mt-8 w-full max-w-xl">
            <div class="relative flex items-center bg-white rounded-2xl shadow-lg p-2">
              <mat-icon class="text-slate-400 ml-3">search</mat-icon>
              <input type="text"
                     [(ngModel)]="query"
                     (keyup.enter)="onQuerySearch()"
                     placeholder="Rechercher un produit, une marque, un créateur..."
                     class="w-full bg-transparent px-3 py-2 text-slate-800 focus:outline-none text-sm sm:text-base">
              <button (click)="onQuerySearch()" class="bg-indigo-600 text-white px-6 py-2.5 rounded-xl font-medium hover:bg-indigo-700 transition-colors shadow-sm">
                Rechercher
              </button>
            </div>
          </div>
          <div class="flex flex-wrap gap-2 mt-5" *ngIf="popularCategories().length">
            <span class="text-xs text-slate-400 self-center mr-1 font-medium">Populaires :</span>
            <a *ngFor="let c of popularCategories().slice(0, 6); trackBy: trackByCategory"
               [routerLink]="['/catalog']"
               [queryParams]="{ categoryId: c.id }"
               class="hero-chip">{{ c.name }}</a>
          </div>
        </div>
      </section>

      <!-- Popular products -->
      <section class="space-y-6">
        <div class="flex items-center justify-between border-b border-slate-200 pb-4">
          <div>
            <h2 class="text-2xl font-bold text-slate-900 tracking-tight">Produits populaires</h2>
            <p class="text-sm text-slate-500 mt-0.5">Les coups de cœur de notre communauté</p>
          </div>
          <a routerLink="/catalog" class="text-sm font-semibold text-indigo-600 hover:text-indigo-800 transition-colors flex items-center gap-1">
            Tout explorer <span>→</span>
          </a>
        </div>
        <div class="grid-products" *ngIf="popularProducts().length; else popularEmpty">
          <app-product-card *ngFor="let p of popularProducts(); trackBy: trackByProduct" [product]="p"></app-product-card>
        </div>
        <ng-template #popularEmpty>
          <div class="grid-products" *ngIf="loading()">
            <div *ngFor="let i of [1,2,3,4]" class="skeleton h-72"></div>
          </div>
          <app-empty-state *ngIf="!loading()"
                          icon="inventory_2"
                          title="Catalogue en cours de chargement"
                          description="Les boutiques préparent leurs articles. Revenez dans un instant."
                          [actionLabel]="'Explorer les boutiques'" [actionLink]="['/stores']"></app-empty-state>
        </ng-template>
      </section>

      <!-- Top-rated stores -->
      <section class="space-y-6">
        <div class="flex items-center justify-between border-b border-slate-200 pb-4">
          <div>
            <h2 class="text-2xl font-bold text-slate-900 tracking-tight">Boutiques recommandées</h2>
            <p class="text-sm text-slate-500 mt-0.5">Des marchands vérifiés et notés 5 étoiles</p>
          </div>
          <a routerLink="/stores" class="text-sm font-semibold text-indigo-600 hover:text-indigo-800 transition-colors flex items-center gap-1">
            Toutes les boutiques <span>→</span>
          </a>
        </div>
        <div class="grid-stores" *ngIf="topStores().length; else storesEmpty">
          <app-store-card *ngFor="let s of topStores(); trackBy: trackByStore" [store]="s"></app-store-card>
        </div>
        <ng-template #storesEmpty>
          <app-empty-state icon="storefront" title="Aucune boutique active pour le moment"></app-empty-state>
        </ng-template>
      </section>

      <!-- New arrivals -->
      <section class="space-y-6">
        <div class="flex items-center justify-between border-b border-slate-200 pb-4">
          <div>
            <h2 class="text-2xl font-bold text-slate-900 tracking-tight">Dernières nouveautés</h2>
            <p class="text-sm text-slate-500 mt-0.5">Fraîchement ajoutées par nos vendeurs</p>
          </div>
          <a routerLink="/catalog" [queryParams]="{ sort: 'createdAt,desc' }" class="text-sm font-semibold text-indigo-600 hover:text-indigo-800 transition-colors flex items-center gap-1">
            Voir tout <span>→</span>
          </a>
        </div>
        <div class="grid-products" *ngIf="newProducts().length; else newEmpty">
          <app-product-card *ngFor="let p of newProducts(); trackBy: trackByProduct" [product]="p"></app-product-card>
        </div>
        <ng-template #newEmpty>
          <app-empty-state icon="new_releases" title="Aucune nouveauté pour le moment"></app-empty-state>
        </ng-template>
      </section>
    </div>
  `,
  styles: [`
    .hero-chip {
      display: inline-block;
      padding: 0.35rem 1rem;
      border-radius: 9999px;
      background: rgba(255, 255, 255, 0.12);
      border: 1px solid rgba(255, 255, 255, 0.2);
      font-size: 0.85rem;
      font-weight: 500;
      color: #f8fafc;
      cursor: pointer;
      transition: all 0.2s ease;
    }
    .hero-chip:hover {
      background: rgba(255, 255, 255, 0.25);
      border-color: rgba(255, 255, 255, 0.4);
    }
  `]
})
export class HomeComponent implements OnInit, OnDestroy {
  private catalogService = inject(CatalogService);
  private storeService = inject(StoreService);
  private router = inject(Router);

  private destroy$ = new Subject<void>();

  query = '';
  popularCategories = signal<CategoryTreeDto[]>([]);
  popularProducts = signal<ProductDto[]>([]);
  newProducts = signal<ProductDto[]>([]);
  topStores = signal<StoreDto[]>([]);
  loading = signal(true);

  ngOnInit(): void {
    this.catalogService.categories(12).pipe(takeUntil(this.destroy$)).subscribe({
      next: page => this.popularCategories.set(page.content),
      error: () => this.popularCategories.set([])
    });

    this.catalogService.listProducts({ size: 8 }).pipe(takeUntil(this.destroy$)).subscribe({
      next: page => this.popularProducts.set(page.content),
      error: () => this.popularProducts.set([])
    });

    this.catalogService.listProducts({ size: 8, sort: 'createdAt,desc' }).pipe(takeUntil(this.destroy$)).subscribe({
      next: page => { this.newProducts.set(page.content); this.loading.set(false); },
      error: () => this.loading.set(false)
    });

    this.storeService.topRatedStores(0, 6).pipe(takeUntil(this.destroy$)).subscribe({
      next: page => this.topStores.set(page.content),
      error: () => this.topStores.set([])
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  onQuerySearch(): void {
    const q = this.query.trim();
    if (q) {
      this.router.navigate(['/catalog'], { queryParams: { q } });
    }
  }

  trackByCategory(_i: number, c: CategoryTreeDto): string { return c.id; }
  trackByProduct(_i: number, p: ProductDto): string { return p.id; }
  trackByStore(_i: number, s: StoreDto): string { return s.id; }
}

