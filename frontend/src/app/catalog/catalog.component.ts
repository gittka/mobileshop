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
  imports: [CommonModule, FormsModule, RouterLink, ProductCardComponent, EmptyStateComponent, MatCardModule, MatIconModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule, MatPaginatorModule, MatProgressSpinnerModule],
  template: `
    <div class="space-y-6">
      <div class="flex flex-col sm:flex-row gap-3 items-end">
        <mat-form-field appearance="outline" class="flex-1">
          <mat-label>Rechercher</mat-label>
          <input matInput [(ngModel)]="q" (keyup.enter)="load(0)">
        </mat-form-field>
        <mat-form-field appearance="outline" class="w-40">
          <mat-label>Prix min</mat-label>
          <input matInput type="number" [(ngModel)]="minPrice">
        </mat-form-field>
        <mat-form-field appearance="outline" class="w-40">
          <mat-label>Prix max</mat-label>
          <input matInput type="number" [(ngModel)]="maxPrice">
        </mat-form-field>
        <mat-form-field appearance="outline" class="w-44">
          <mat-label>Tri</mat-label>
          <mat-select [(ngModel)]="sort">
            <mat-option value="">Pertinence</mat-option>
            <mat-option value="basePrice,asc">Prix croissant</mat-option>
            <mat-option value="basePrice,desc">Prix décroissant</mat-option>
            <mat-option value="createdAt,desc">Nouveautés</mat-option>
          </mat-select>
        </mat-form-field>
        <button mat-flat-button color="primary" (click)="load(0)">Filtrer</button>
      </div>

      <div class="grid-products" *ngIf="loading(); else loaded">
        <div *ngFor="let i of [1,2,3,4,5,6,7,8]" class="skeleton h-64"></div>
      </div>
      <ng-template #loaded>
        <div class="grid-products" *ngIf="products().length; else empty">
          <app-product-card *ngFor="let p of products()" [product]="p"></app-product-card>
        </div>
        <ng-template #empty>
          <app-empty-state icon="search_off" title="Aucun produit" description="Aucun résultat pour ces filtres." [actionLabel]="'Réinitialiser'" [actionLink]="['/catalog']"></app-empty-state>
        </ng-template>
      </ng-template>

      <mat-paginator [length]="total()" [pageSize]="size" [pageIndex]="page" (page)="onPage($event)" *ngIf="total() > 0"></mat-paginator>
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
    <div *ngIf="!loading() && product()" class="grid grid-cols-1 md:grid-cols-2 gap-8">
      <div>
        <img [src]="mainImage()" class="w-full rounded-2xl object-cover max-h-[480px]" alt="">
        <div class="flex gap-2 mt-3 flex-wrap">
          <img *ngFor="let img of product()!.images" [src]="img.url" (click)="selectedImage.set(img.url)" class="w-16 h-16 rounded-lg object-cover cursor-pointer border" [class.border-indigo-500]="selectedImage()===img.url">
        </div>
      </div>
      <div class="space-y-4">
        <h1 class="text-2xl font-bold">{{ product()!.name }}</h1>
        <p class="text-gray-500">{{ product()!.shortDescription || product()!.description }}</p>
        <div class="flex items-center gap-2">
          <app-rating [value]="stats()?.averageRating || 0" [showValue]="true"></app-rating>
          <span class="text-sm text-gray-500">({{ stats()?.reviewCount || 0 }} avis)</span>
        </div>
        <div class="text-3xl font-bold text-indigo-700">{{ formatXAF(product()!.basePrice, product()!.currency) }}</div>
        <div *ngIf="product()!.compareAtPrice" class="text-sm text-gray-400 line-through">{{ formatXAF(product()!.compareAtPrice, product()!.currency) }}</div>
        <div class="flex items-center gap-3">
          <label>Quantité</label>
          <input type="number" min="1" [(ngModel)]="qty" class="border rounded px-2 py-1 w-20">
        </div>
        <div class="flex gap-3">
          <button mat-stroked-button color="primary" (click)="addToCart()">Ajouter au panier</button>
          <button mat-flat-button color="primary" (click)="buyNow()">Acheter</button>
        </div>
        <a [routerLink]="['/stores', product()!.storeId]" class="text-indigo-600 text-sm hover:underline">Voir la boutique →</a>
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
