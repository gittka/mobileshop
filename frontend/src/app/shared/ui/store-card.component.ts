import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { StoreDto } from '../store.service';
import { RatingStars } from './rating.component';

/** Store tile for home / catalog store grids. */
@Component({
  selector: 'app-store-card',
  standalone: true,
  imports: [CommonModule, RouterLink, MatCardModule, MatIconModule, RatingStars],
  template: `
    <a [routerLink]="['/stores', store.id]" class="block h-full focus:outline-none group">
      <div class="bg-white rounded-2xl border border-slate-200 shadow-sm hover:shadow-xl transition-all duration-300 h-full flex flex-col overflow-hidden">
        <div class="relative w-full h-36 bg-slate-800 overflow-hidden">
          <img *ngIf="store.bannerUrl || store.logoUrl"
               [src]="store.bannerUrl || store.logoUrl"
               [alt]="store.name"
               loading="lazy"
               class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
               onerror="this.style.display='none'" />
          <div *ngIf="!(store.bannerUrl || store.logoUrl)"
               class="w-full h-full flex items-center justify-center bg-gradient-to-br from-indigo-800 to-slate-900 text-white">
            <mat-icon class="text-4xl">storefront</mat-icon>
          </div>
          <span *ngIf="store.status === 'ACTIVE' || store.isActive"
                class="absolute bottom-3 left-3 bg-emerald-600 text-white px-2.5 py-1 rounded-full text-xs font-semibold uppercase tracking-wider shadow-sm">
            Vérifiée
          </span>
        </div>

        <div class="p-5 flex flex-col flex-1">
          <div class="flex items-center gap-3">
            <img *ngIf="store.logoUrl"
                 [src]="store.logoUrl" [alt]="store.name"
                 class="w-12 h-12 rounded-full object-cover border-2 border-white shadow-md -mt-8 bg-white"
                 onerror="this.style.display='none'" />
            <div class="min-w-0 flex-1">
              <h3 class="font-bold text-slate-900 text-base truncate group-hover:text-indigo-600 transition-colors" [title]="store.name">{{ store.name }}</h3>
              <p class="text-xs text-slate-500 flex items-center gap-1 mt-0.5" *ngIf="location()">
                <mat-icon class="!text-sm text-slate-400">place</mat-icon>
                <span class="truncate">{{ location() }}</span>
              </p>
            </div>
          </div>

          <p class="text-xs text-slate-600 mt-3 line-clamp-2" *ngIf="store.description">
            {{ store.description }}
          </p>

          <div class="mt-auto pt-4 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
            <div class="flex items-center gap-1">
              <app-rating [value]="store.ratingAverage ?? 0" [showValue]="false" [size]="0.8"></app-rating>
              <span class="font-medium text-slate-700 ml-1">{{ ratingLabel() }}</span>
              <span class="text-slate-400">({{ store.ratingCount ?? 0 }})</span>
            </div>
            <span class="font-medium text-indigo-600 bg-indigo-50 px-2.5 py-1 rounded-full">
              {{ store.totalProducts ?? 0 }} produit{{ (store.totalProducts ?? 0) > 1 ? 's' : '' }}
            </span>
          </div>
        </div>
      </div>
    </a>
  `
})
export class StoreCardComponent {
  @Input() store!: StoreDto;

  location(): string {
    const parts = [this.store.city, this.store.country].filter(Boolean);
    return parts.join(', ');
  }

  ratingLabel(): string {
    return this.store.ratingAverage != null ? this.store.ratingAverage.toFixed(1) : '—';
  }
}

