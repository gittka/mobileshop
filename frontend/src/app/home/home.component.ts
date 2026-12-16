import { Component, OnDestroy, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatChipsModule } from '@angular/material/chips';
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
    CommonModule, RouterLink, FormsModule,
    MatCardModule, MatIconModule, MatFormFieldModule, MatInputModule, MatChipsModule,
    ProductCardComponent, StoreCardComponent, EmptyStateComponent
  ],
  template: `
    <div class="space-y-12">
      <!-- Hero -->
      <section class="rounded-2xl overflow-hidden flex flex-col justify-center p-8 md:p-14 text-white bg-gradient-to-br from-indigo-700 via-slate-800 to-slate-900">
        <h1 class="text-3xl md:text-5xl font-bold leading-tight">Le marketplace multi-boutiques</h1>
        <p class="mt-3 text-slate-300 max-w-xl">
          Découvrez des boutiques indépendantes, comparez, commandez en toute confiance.
        </p>
        <div class="mt-6 w-full max-w-lg">
          <mat-form-field appearance="outline" class="hero-search !m-0" color="primary">
            <mat-label>Rechercher un produit…</mat-label>
            <input matInput [(ngModel)]="query" (blur)="onQueryBlur()" placeholder="Ex. : sneakers, café, montre…">
            <mat-icon matSuffix>search</mat-icon>
          </mat-form-field>
        </div>
        <div class="flex flex-wrap gap-2 mt-4" *ngIf="popularCategories().length">
          <a *ngFor="let c of popularCategories(); trackBy: trackByCategory"
             [routerLink]="['/catalog']"
             [queryParams]="{ categoryId: c.id }"
             class="hero-chip">{{ c.name }}</a>
        </div>
      </section>

      <!-- Popular products -->
      <section>
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-xl font-bold text-gray-800">Produits populaires</h2>
          <a routerLink="/catalog" class="text-sm text-indigo-600 font-medium hover:underline">Tout le catalogue →</a>
        </div>
        <div class="grid-products" *ngIf="popularProducts().length; else popularEmpty">
          <app-product-card *ngFor="let p of popularProducts(); trackBy: trackByProduct" [product]="p"></app-product-card>
        </div>
        <ng-template #popularEmpty>
          <div class="grid-products" *ngIf="loading()">
            <div *ngFor="let i of [1,2,3,4]" class="skeleton h-64"></div>
          </div>
          <app-empty-state *ngIf="!loading()"
                          icon="inventory_2"
                          title="Catalogue en cours de construction"
                          description="Les boutiques ajoutent leurs produits. Revenez bientôt ou explorez les boutiques ci-dessous."
                          [actionLabel]="'Voir les boutiques'" [actionLink]="['/stores']"></app-empty-state>
        </ng-template>
      </section>

      <!-- Top-rated stores -->
      <section>
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-xl font-bold text-gray-800">Boutiques recommandées</h2>
          <a routerLink="/stores" class="text-sm text-indigo-600 font-medium hover:underline">Toutes les boutiques →</a>
        </div>
        <div class="grid-stores" *ngIf="topStores().length; else storesEmpty">
          <app-store-card *ngFor="let s of topStores(); trackBy: trackByStore" [store]="s"></app-store-card>
        </div>
        <ng-template #storesEmpty>
          <app-empty-state icon="storefront" title="Aucune boutique en ligne pour l'instant"></app-empty-state>
        </ng-template>
      </section>

      <!-- New arrivals -->
      <section>
        <h2 class="text-xl font-bold text-gray-800 mb-4">Nouveautés</h2>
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
    .hero-search .mat-mdc-form-field-subscript-wrapper { display: none; }
    .hero-chip {
      display: inline-block;
      padding: 0.35rem 0.9rem;
      border-radius: 9999px;
      background: rgba(255,255,255,.15);
      font-size: 0.85rem;
      font-weight: 500;
      cursor: pointer;
      transition: background .15s;
    }
    .hero-chip:hover { background: rgba(255,255,255,.3); }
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

  /** Hero search -> catalog route on blur/enter. */
  onQueryBlur(): void {
    const q = this.query.trim();
    if (q) this.router.navigate(['/catalog'], { queryParams: { q } });
  }

  trackByCategory(_i: number, c: CategoryTreeDto): string { return c.id; }
  trackByProduct(_i: number, p: ProductDto): string { return p.id; }
  trackByStore(_i: number, s: StoreDto): string { return s.id; }
}
