import { Component, OnInit, signal, inject, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { CatalogService, ProductDto, ProductListParams } from '../shared/catalog.service';
import { StoreService, StoreDto } from '../shared/store.service';
import { ReviewService, ProductReviewStatsDto } from '../shared/review.service';
import { CartService } from '../shared/cart.service';
import { SnackbarService } from '../shared/snackbar.service';
import { ProductCardComponent } from '../shared/ui/product-card.component';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';
import { RatingStars } from '../shared/ui/rating.component';
import { formatXAF } from '../shared/http.util';
import { errText } from '../shared/http.util';

@Component({
  selector: 'app-catalog-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ProductCardComponent, EmptyStateComponent, MatCardModule, MatIconModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatPaginatorModule, MatProgressSpinnerModule],
  template: `
    <div class="space-y-6 max-w-[1280px] mx-auto">
      <div class="flex flex-col sm:flex-row gap-3 items-stretch sm:items-end bg-white p-4 rounded-2xl border border-slate-200 shadow-sm">
        <div class="flex-1">
          <label class="text-xs font-semibold text-slate-500 uppercase tracking-wider block mb-1.5">Recherche</label>
          <mat-form-field appearance="outline" class="w-full">
            <mat-label>Rechercher un produit</mat-label>
            <input matInput [(ngModel)]="q" (keyup.enter)="load(0)" placeholder="Ex. : sneakers, café…">
          </mat-form-field>
        </div>
        <div>
          <label class="text-xs font-semibold text-slate-500 uppercase tracking-wider block mb-1.5">Prix min</label>
          <mat-form-field appearance="outline" class="w-full min-w-[120px]">
            <input matInput type="number" [(ngModel)]="minPrice" placeholder="0">
          </mat-form-field>
        </div>
        <div>
          <label class="text-xs font-semibold text-slate-500 uppercase tracking-wider block mb-1.5">Prix max</label>
          <mat-form-field appearance="outline" class="w-full min-w-[120px]">
            <input matInput type="number" [(ngModel)]="maxPrice" placeholder="Infini">
          </mat-form-field>
        </div>
        <div>
          <label class="text-xs font-semibold text-slate-500 uppercase tracking-wider block mb-1.5">Trier par</label>
          <mat-form-field appearance="outline" class="w-full min-w-[160px]">
            <mat-select [(ngModel)]="sort">
              <mat-option value="">Pertinence</mat-option>
              <mat-option value="basePrice,asc">Prix croissant</mat-option>
              <mat-option value="basePrice,desc">Prix décroissant</mat-option>
              <mat-option value="createdAt,desc">Nouveautés</mat-option>
            </mat-select>
          </mat-form-field>
        </div>
        <button mat-flat-button color="primary" class="h-full min-h-[56px]" (click)="load(0)">Filtrer</button>
      </div>

      <div class="grid-products" *ngIf="loading(); else loaded">
        <div *ngFor="let i of [1,2,3,4,5,6,7,8]" class="skeleton h-72"></div>
      </div>
      <ng-template #loaded>
        <div class="grid-products" *ngIf="products().length; else empty">
          <app-product-card *ngFor="let p of products()" [product]="p"></app-product-card>
        </div>
        <ng-template #empty>
          <app-empty-state icon="search_off" title="Aucun produit" description="Aucun résultat pour ces filtres." [actionLabel]="'Réinitialiser'" [actionLink]="['/catalog']"></app-empty-state>
        </ng-template>
      </ng-template>

      <mat-paginator [length]="total()" [pageSize]="size" [pageIndex]="page" (page)="onPage($event)" *ngIf="total() > 0"
                     class="bg-white rounded-xl shadow-sm border border-slate-200"></mat-paginator>
    </div>
  `
})
export class CatalogListComponent implements OnInit {
  private catalogService = inject(CatalogService);
  private storeService = inject(StoreService);
  private route = inject(ActivatedRoute);

  loading = signal(true);
  products = signal<ProductDto[]>([]);
  total = signal(0);
  page = 0;
  size = 20;

  q = '';
  minPrice: number | null = null;
  maxPrice: number | null = null;
  sort = '';

  ngOnInit(): void {
    this.route.queryParams.subscribe(qp => {
      if (qp['q'] != null) this.q = qp['q'];
      if (qp['categoryId'] != null) this.categoryId = qp['categoryId'];
      if (qp['sort'] != null) this.sort = qp['sort'];
      this.load(0);
    });
  }

  private categoryId?: string;

  load(p: number): void {
    this.loading.set(true);
    const params: ProductListParams = { q: this.q || undefined, categoryId: this.categoryId, minPrice: this.minPrice ?? undefined, maxPrice: this.maxPrice ?? undefined, page: p, size: this.size, sort: this.sort || undefined };
    this.catalogService.listProducts(params).subscribe({
      next: pg => {
        this.products.set(pg.content);
        this.total.set(pg.totalElements);
        this.page = pg.page ?? p;
        this.loading.set(false);
        // attach store names
        this.attachStoreNames(pg.content);
      },
      error: () => this.loading.set(false)
    });
  }

  private attachStoreNames(products: ProductDto[]): void {
    const ids = [...new Set(products.map(p => p.storeId))];
    if (!ids.length) return;
    this.storeService.listStores(undefined, 0, 100).subscribe({
      next: pg => {
        const map = new Map(pg.content.map(s => [s.id, s.name]));
        this.products.set(products.map(p => ({ ...p, storeName: map.get(p.storeId) || 'Boutique' } as any)));
      },
      error: () => {}
    });
  }

  onPage(e: PageEvent): void { this.load(e.pageIndex); }
}

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, RatingStars, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, MatFormFieldModule, MatInputModule],
  template: `
    <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
    <div *ngIf="!loading() && product()" class="max-w-[1280px] mx-auto grid grid-cols-1 md:grid-cols-2 gap-10">
      <div class="space-y-4">
        <div class="bg-white rounded-3xl border border-slate-200 shadow-sm overflow-hidden">
          <div class="relative w-full h-[320px] md:h-[440px] bg-slate-100">
            <img [src]="mainImage()" class="w-full h-full object-cover" alt="" *ngIf="mainImage() else noMain">
            <ng-template #noMain>
              <div class="w-full h-full flex items-center justify-center text-slate-400"><mat-icon class="text-5xl">image</mat-icon></div>
            </ng-template>
          </div>
        </div>
        <div class="flex gap-3 flex-wrap" *ngIf="product()!.images?.length">
          <img *ngFor="let img of product()!.images" [src]="img.url" (click)="selectedImage.set(img.url)"
               class="w-16 h-16 md:w-20 md:h-20 rounded-xl object-cover cursor-pointer border-2 transition-all shadow-sm"
               [class.border-indigo-600]="selectedImage()===img.url" [class.border-transparent]="selectedImage()!==img.url">
        </div>
      </div>
      <div class="space-y-5 flex flex-col justify-center">
        <div>
          <p class="text-xs font-semibold uppercase tracking-widest text-indigo-600 mb-1" *ngIf="product()!.category">
            {{ product()!.category?.name }}
          </p>
          <h1 class="text-3xl md:text-4xl font-extrabold tracking-tight text-slate-900">{{ product()!.name }}</h1>
          <p class="text-sm text-slate-500 mt-2" *ngIf="product()!.brand">
            Par <span class="font-medium text-slate-700">{{ product()!.brand?.name }}</span>
          </p>
        </div>

        <div class="flex items-center gap-3">
          <app-rating [value]="stats()?.averageRating || 0" [showValue]="true" [size]="1.2"></app-rating>
          <a [routerLink]="['/review', product()!.id]" class="text-sm text-slate-500 hover:text-indigo-600 transition-colors">
            ({{ stats()?.reviewCount || 0 }} avis)
          </a>
        </div>

        <div class="space-y-1">
          <div class="flex items-baseline gap-3">
            <span class="text-4xl font-extrabold text-indigo-700">{{ formatXAF(product()!.basePrice, product()!.currency) }}</span>
            <span *ngIf="product()!.compareAtPrice" class="text-lg text-slate-400 line-through font-medium">{{ formatXAF(product()!.compareAtPrice, product()!.currency) }}</span>
          </div>
          <p class="text-xs text-emerald-600 font-medium" *ngIf="product()!.totalStock !== undefined && product()!.trackInventory">
            {{ product()!.totalStock! > 0 ? product()!.totalStock! + ' articles en stock' : 'Épuisé' }}
          </p>
        </div>

        <p class="text-sm text-slate-600 leading-relaxed">{{ product()!.shortDescription || product()!.description }}</p>

        <div class="pt-4">
          <label class="text-xs font-semibold text-slate-500 uppercase tracking-wider block mb-2">Quantité</label>
          <div class="inline-flex items-center bg-white border border-slate-300 rounded-xl shadow-sm">
            <button mat-icon-button (click)="decQty()" class="rounded-l-xl"><mat-icon>remove</mat-icon></button>
            <input type="number" min="1" [(ngModel)]="qty" class="w-16 text-center bg-transparent border-l border-r border-slate-200 focus:outline-none" />
            <button mat-icon-button (click)="incQty()" class="rounded-r-xl"><mat-icon>add</mat-icon></button>
          </div>
        </div>

        <div class="flex flex-col sm:flex-row gap-3">
          <button mat-stroked-button color="primary" class="h-12 text-sm font-bold uppercase tracking-wider" (click)="addToCart()">
            <mat-icon class="mr-1">shopping_cart</mat-icon> Ajouter au panier
          </button>
          <button mat-flat-button color="primary" class="h-12 text-sm font-bold uppercase tracking-wider shadow-md" (click)="buyNow()">
            Acheter maintenant
          </button>
        </div>

        <div class="border-t border-slate-200 pt-4 mt-4">
          <a [routerLink]="['/stores', product()!.storeId]" class="text-indigo-600 text-sm font-medium hover:underline flex items-center gap-1.5">
            <mat-icon class="text-base">storefront</mat-icon> Voir la boutique
          </a>
        </div>
      </div>
    </div>
  `
})
export class ProductDetailComponent implements OnInit {
  private catalogService = inject(CatalogService);
  private reviewService = inject(ReviewService);
  private cartService = inject(CartService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snackbar = inject(SnackbarService);

  product = signal<ProductDto | null>(null);
  stats = signal<ProductReviewStatsDto | null>(null);
  selectedImage = signal<string>('');
  loading = signal(true);
  qty = 1;

  formatXAF = formatXAF;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('productId') || this.route.snapshot.paramMap.get('id');
    if (!id) { this.loading.set(false); return; }
    this.catalogService.getProduct(id).subscribe({
      next: p => { this.product.set(p); this.selectedImage.set(p.images?.[0]?.url || ''); this.loading.set(false); },
      error: () => this.loading.set(false)
    });
    this.reviewService.productStats(id).subscribe({ next: s => this.stats.set(s), error: () => {} });
  }

  mainImage(): string { return this.selectedImage() || this.product()?.images?.[0]?.url || ''; }

  incQty(): void { this.qty = Math.min(99, this.qty + 1); }
  decQty(): void { this.qty = Math.max(1, this.qty - 1); }

  addToCart(): void {
    const p = this.product(); if (!p) return;
    const v = p.variants?.find(x => x.isDefault) || p.variants?.[0];
    this.cartService.addOrIncrement({ productId: p.id, variantId: v?.id, quantity: this.qty }).subscribe({
      next: () => this.snackbar.success('Ajouté au panier'),
      error: e => this.snackbar.error(errText(e, 'Erreur panier'))
    });
  }

  buyNow(): void {
    this.addToCart();
    this.router.navigate(['/cart']);
  }
}

