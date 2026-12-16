import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatBadgeModule } from '@angular/material/badge';
import { ProductDto } from '../catalog.service';
import { formatXAF } from '../http.util';
import { RatingStars } from './rating.component';

/** Reusable product tile used across home, catalog and store screens. */
@Component({
  selector: 'app-product-card',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatIconModule, MatBadgeModule, RatingStars],
  template: `
    <a [routerLink]="['/product', product.id]" class="block h-full focus:outline-none">
      <mat-card class="product-card h-full flex flex-col hover:shadow-lg transition-shadow">
        <div class="relative">
          <img
            *ngIf="firstImage(); else placeholder"
            [src]="firstImage()"
            [alt]="product.name"
            loading="lazy"
            onerror="this.classList.add('broken')" />
          <ng-template #placeholder>
            <div class="image-fallback flex items-center justify-center">
              <mat-icon image>image</mat-icon>
            </div>
          </ng-template>

          <span *ngIf="product.compareAtPrice && product.compareAtPrice > product.basePrice"
                class="price-tag badge badge-rejected">Promo</span>
        </div>

        <mat-card-content class="flex-1 flex flex-col">
          <p class="text-xs text-gray-400 uppercase tracking-wide mb-1" *ngIf="product.brand?.name">
            {{ product.brand?.name }}
          </p>
          <h3 class="line-clamp-2 font-semibold text-gray-800" [title]="product.name">{{ product.name }}</h3>

          <div class="mt-auto pt-3">
            <div class="flex items-baseline gap-2">
              <span class="font-bold text-lg text-indigo-700">{{ formatXAF(product.basePrice, product.currency) }}</span>
              <span *ngIf="product.compareAtPrice && product.compareAtPrice > product.basePrice"
                    class="text-sm text-gray-400 line-through">{{ formatXAF(product.compareAtPrice, product.currency) }}</span>
            </div>
            <div class="flex items-center justify-between mt-2">
              <div class="text-xs text-gray-500">
                <mat-icon class="!text-sm">storefront</mat-icon>
                {{ product.storeName || 'Boutique' }}
              </div>
              <span class="text-xs text-gray-400" *ngIf="product.totalStock !== undefined && product.trackInventory">
                {{ product.totalStock > 0 ? product.totalStock + ' en stock' : 'Épuisé' }}
              </span>
            </div>
          </div>
        </mat-card-content>
      </mat-card>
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
