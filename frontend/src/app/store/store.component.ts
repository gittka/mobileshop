import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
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
  imports: [CommonModule, FormsModule, RouterLink, StoreCardComponent, EmptyStateComponent, MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatProgressSpinnerModule, MatPaginatorModule, MatIconModule],
  template: `
    <div class="space-y-6">
      <div class="flex gap-3">
        <mat-form-field appearance="outline" class="flex-1"><mat-label>Rechercher une boutique</mat-label><input matInput [(ngModel)]="q" (keyup.enter)="load(0)"></mat-form-field>
        <button mat-flat-button color="primary" (click)="load(0)">Rechercher</button>
      </div>
      <div class="grid-stores" *ngIf="loading(); else loaded"><div *ngFor="let i of [1,2,3]" class="skeleton h-48"></div></div>
      <ng-template #loaded>
        <div class="grid-stores" *ngIf="stores().length; else empty"><app-store-card *ngFor="let s of stores()" [store]="s"></app-store-card></div>
        <ng-template #empty><app-empty-state icon="storefront" title="Aucune boutique" [actionLabel]="'Réinitialiser'" [actionLink]="['/stores']"></app-empty-state></ng-template>
      </ng-template>
      <mat-paginator [length]="total()" [pageSize]="size" [pageIndex]="page" (page)="onPage($event)" *ngIf="total()>0"></mat-paginator>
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
  imports: [CommonModule, RouterLink, ProductCardComponent, EmptyStateComponent, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, RatingStars],
  template: `
    <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
    <div *ngIf="!loading() && store()" class="space-y-6">
      <div class="relative rounded-2xl overflow-hidden h-48 bg-slate-200">
        <img *ngIf="store()!.bannerUrl" [src]="store()!.bannerUrl" class="w-full h-full object-cover">
      </div>
      <div class="flex items-center gap-4">
        <img *ngIf="store()!.logoUrl" [src]="store()!.logoUrl" class="w-20 h-20 rounded-full border-4 border-white -mt-10">
        <div>
          <h1 class="text-2xl font-bold">{{ store()!.name }}</h1>
          <app-rating [value]="store()!.ratingAverage || 0" [showValue]="true"></app-rating>
          <p class="text-sm text-gray-500">{{ store()!.city }} {{ store()!.country }}</p>
        </div>
      </div>
      <p class="text-gray-600">{{ store()!.description }}</p>
      <h2 class="text-xl font-bold">Produits</h2>
      <div class="grid-products" *ngIf="products().length; else empty"><app-product-card *ngFor="let p of products()" [product]="p"></app-product-card></div>
      <ng-template #empty><app-empty-state icon="inventory_2" title="Aucun produit"></app-empty-state></ng-template>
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
