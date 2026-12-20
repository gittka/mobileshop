import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { ProductDto } from '../catalog.service';
import { formatXAF } from '../http.util';
import { RatingStars } from './rating.component';

/** Reusable product tile used across home, catalog and store screens. */
@Component({
  selector: 'app-product-card',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatIconModule],
  template: `
    <a [routerLink]="['/product', product.id]" class="block h-full focus:outline-none group">
      <div class="bg-white rounded-2xl border border-slate-200 shadow-sm hover:shadow-xl transition-all duration-300 h-full flex flex-col overflow-hidden">
        <div class="relative w-full h-52 bg-slate-100 overflow-hidden">
          <img
            *ngIf="firstImage(); else placeholder"
            [src]="firstImage()"
            [alt]="product.name"
            loading="lazy"
            class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
            onerror="this.style.display='none'" />
          <ng-template #placeholder>
            <div class="w-full h-full flex items-center justify-center text-slate-400">
              <mat-icon class="text-4xl">image</mat-icon>
            </div>
          </ng-template>

          <span *ngIf="product.compareAtPrice && product.compareAtPrice > product.basePrice"
                class="absolute top-3 left-3 bg-rose-600 text-white px-2.5 py-1 rounded-full text-xs font-semibold uppercase tracking-wider shadow-sm">
            Promo
          </span>
        </div>

        <div class="p-5 flex-1 flex flex-col justify-between">
          <div>
            <p class="text-xs font-medium text-slate-400 uppercase tracking-wider mb-1.5" *ngIf="product.brand?.name">
              {{ product.brand?.name }}
            </p>
            <h3 class="font-bold text-slate-800 text-base line-clamp-2 group-hover:text-indigo-600 transition-colors" [title]="product.name">
              {{ product.name }}
            </h3>
          </div>

          <div class="mt-4 pt-3 border-t border-slate-100">
            <div class="flex items-baseline gap-2">
              <span class="font-extrabold text-lg text-indigo-700">{{ formatXAF(product.basePrice, product.currency) }}</span>
              <span *ngIf="product.compareAtPrice && product.compareAtPrice > product.basePrice"
                    class="text-xs text-slate-400 line-through">{{ formatXAF(product.compareAtPrice, product.currency) }}</span>
            </div>
            <div class="flex items-center justify-between mt-2">
              <div class="text-xs text-slate-500 flex items-center gap-1">
                <mat-icon class="!text-sm text-slate-400">storefront</mat-icon>
                <span class="truncate max-w-[120px]">{{ product.storeName || 'Boutique' }}</span>
              </div>
              <span class="text-xs font-medium text-emerald-600" *ngIf="product.totalStock !== undefined && product.trackInventory">
                {{ product.totalStock > 0 ? product.totalStock + ' en stock' : 'Épuisé' }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </a>
  `
})
export class ProductCardComponent {
  @Input() product!: ProductDto & { storeName?: string };
  formatXAF = formatXAF;

  firstImage(): string | undefined {
    if (!this.product) return undefined;
    if (this.product.images && this.product.images.length) {
      return this.product.images
        .slice()
        .sort((a, b) => (a.isMain ? -1 : a.position ?? 99) - (b.isMain ? -1 : b.position ?? 99))[0].url;
    }
    return undefined;
  }
}

