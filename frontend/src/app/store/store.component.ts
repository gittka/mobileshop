import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { StoreService, StoreDto } from '../shared/store.service';
import { CatalogService, ProductDto } from '../shared/catalog.service';
import { ReviewService } from '../shared/review.service';
import { StoreCardComponent } from '../shared/ui/store-card.component';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';
import { ProductCardComponent } from '../shared/ui/product-card.component';
import { RatingStars } from '../shared/ui/rating.component';

@Component({
  selector: 'app-store-list',
  standalone: true,
  imports: [CommonModule, FormsModule, StoreCardComponent, EmptyStateComponent, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatProgressSpinnerModule, MatPaginatorModule, MatIconModule],
  template: `
    <div class="space-y-6 max-w-[1280px] mx-auto">
      <div class="flex flex-col sm:flex-row gap-3 items-stretch sm:items-center bg-white p-4 rounded-2xl border border-slate-200 shadow-sm">
        <mat-form-field appearance="outline" class="flex-1"><mat-label>Rechercher une boutique</mat-label><input matInput [(ngModel)]="q" (keyup.enter)="load(0)"></mat-form-field>
        <button mat-flat-button color="primary" class="min-h-[56px]" (click)="load(0)">Rechercher</button>
      </div>
      <div class="grid-stores" *ngIf="loading(); else loaded"><div *ngFor="let i of [1,2,3]" class="skeleton h-48"></div></div>
      <ng-template #loaded>
        <div class="grid-stores" *ngIf="stores().length; else empty"><app-store-card *ngFor="let s of stores()" [store]="s"></app-store-card></div>
        <ng-template #empty><app-empty-state icon="storefront" title="Aucune boutique" [actionLabel]="'Réinitialiser'" [actionLink]="['/stores']"></app-empty-state></ng-template>
      </ng-template>
      <mat-paginator [length]="total()" [pageSize]="size" [pageIndex]="page" (page)="onPage($event)" *ngIf="total()>0" class="bg-white rounded-xl shadow-sm border border-slate-200"></mat-paginator>
    </div>
  `
})
export class StoreListComponent implements OnInit {
  private storeService = inject(StoreService);
  loading = signal(true); stores = signal<StoreDto[]>([]); total = signal(0); page = 0; size = 12; q = '';
  ngOnInit(): void { this.load(0); }
  load(p: number): void {
    this.loading.set(true);
    this.storeService.listStores(this.q || undefined, p, this.size).subscribe({
      next: pg => { this.stores.set(pg.content); this.total.set(pg.totalElements); this.page = pg.page ?? p; this.loading.set(false); },
      error: () => this.loading.set(false)
    });
  }
  onPage(e: PageEvent): void { this.load(e.pageIndex); }
}

@Component({
  selector: 'app-store-detail',
  standalone: true,
  imports: [CommonModule, ProductCardComponent, EmptyStateComponent, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, RatingStars],
  template: `
    <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
    <div *ngIf="!loading() && store()" class="space-y-8 max-w-[1280px] mx-auto">
      <div class="relative rounded-3xl overflow-hidden h-48 sm:h-56 bg-gradient-to-br from-indigo-800 to-slate-900 shadow-sm">
        <img *ngIf="store()!.bannerUrl" [src]="store()!.bannerUrl" class="w-full h-full object-cover">
      </div>
      <div class="flex flex-col sm:flex-row sm:items-center gap-4 sm:gap-6 -mt-8 sm:-mt-10 relative px-1 sm:px-4">
        <div class="h-20 w-20 sm:h-24 sm:w-24 rounded-full bg-white p-1 shadow-md shrink-0 self-center sm:self-auto">
          <img *ngIf="store()!.logoUrl; else noLogo" [src]="store()!.logoUrl" class="w-full h-full rounded-full object-cover bg-white">
          <ng-template #noLogo>
            <div class="w-full h-full rounded-full flex items-center justify-center bg-indigo-100 text-indigo-600 font-bold text-2xl">
              {{ store()!.name.charAt(0) || '?' }}
            </div>
          </ng-template>
        </div>
        <div class="min-w-0">
          <div class="flex flex-wrap items-center gap-2.5">
            <h1 class="text-2xl sm:text-3xl font-extrabold tracking-tight text-slate-900">{{ store()!.name }}</h1>
            <span class="badge bg-emerald-100 text-emerald-800" *ngIf="store()!.isActive || store()!.status === 'ACTIVE'">Vérifiée</span>
          </div>
          <div class="flex flex-wrap items-center gap-3 mt-1.5">
            <app-rating [value]="store()!.ratingAverage || 0" [showValue]="true"></app-rating>
            <p class="text-sm text-slate-500 flex items-center gap-1" *ngIf="store()!.city">
              <mat-icon class="text-base text-slate-400">location_on</mat-icon>{{ store()!.city }}{{ store()!.country ? ', ' + store()!.country : '' }}
            </p>
          </div>
        </div>
      </div>
      <p class="text-slate-600 leading-relaxed max-w-3xl" *ngIf="store()!.description">{{ store()!.description }}</p>
      <div class="flex items-center gap-3 border-t border-slate-200 pt-6">
        <h2 class="text-xl font-bold text-slate-900">Produits</h2>
        <span class="text-sm text-slate-500" *ngIf="products().length">{{ products().length }} article{{ products().length > 1 ? 's' : '' }}</span>
      </div>
      <div class="grid-products" *ngIf="products().length; else empty"><app-product-card *ngFor="let p of products()" [product]="p"></app-product-card></div>
      <ng-template #empty><app-empty-state icon="inventory_2" title="Aucun produit" description="Cette boutique n'a pas encore de produits publiés."></app-empty-state></ng-template>
    </div>
  `
})
export class StoreDetailComponent implements OnInit {
  private storeService = inject(StoreService);
  private catalogService = inject(CatalogService);
  private route = inject(ActivatedRoute);
  store = signal<StoreDto | null>(null); products = signal<ProductDto[]>([]); loading = signal(true);
  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('storeId') || this.route.snapshot.paramMap.get('id');
    if (!id) { this.loading.set(false); return; }
    this.storeService.getStore(id).subscribe({ next: s => { this.store.set(s); this.loading.set(false); }, error: () => this.loading.set(false) });
    this.catalogService.productsByStore(id).subscribe({ next: pg => this.products.set(pg.content), error: () => {} });
  }
}
