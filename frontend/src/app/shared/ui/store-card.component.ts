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
    <a [routerLink]="['/stores', store.id]" class="block h-full focus:outline-none">
      <mat-card class="store-card h-full hover:shadow-lg transition-shadow">
        <div class="store-banner relative overflow-hidden">
          <img *ngIf="store.bannerUrl || store.logoUrl"
               [src]="store.bannerUrl || store.logoUrl"
               [alt]="store.name"
               loading="lazy"
               class="w-full h-32 object-cover"
               onerror="this.classList.add('broken')" />
          <div *ngIf="!(store.bannerUrl || store.logoUrl)"
               class="w-full h-32 flex items-center justify-center bg-gradient-to-br from-slate-700 to-slate-900 text-white">
            <mat-icon class="text-4xl">storefront</mat-icon>
          </div>
          <span *ngIf="store.status === 'ACTIVE' || store.isActive"
                class="badge badge-active absolute bottom-2 left-2">Vérifiée</span>
        </div>

        <mat-card-content class="flex flex-col flex-1">
          <div class="flex items-center gap-3">
            <img *ngIf="store.logoUrl"
                 [src]="store.logoUrl" [alt]="store.name"
                 class="w-10 h-10 rounded-full object-cover border"
                 onerror="this.style.display='none'" />
            <div class="min-w-0">
              <h3 class="font-semibold text-gray-800 truncate" [title]="store.name">{{ store.name }}</h3>
              <p class="text-xs text-gray-500 flex items-center gap-1" *ngIf="location()">
                <mat-icon class="!text-base">place</mat-icon>
                {{ location() }}
              </p>
            </div>
          </div>

          <div class="mt-3 flex items-center gap-2">
            <app-rating [value]="store.ratingAverage ?? 0" [showValue]="false" [size]="0.85"></app-rating>
            <span class="text-xs text-gray-500">{{ ratingLabel() }}
              ({{ store.ratingCount ?? 0 }} avis)</span>
          </div>

          <p class="text-xs text-gray-500 mt-2">
            {{ store.totalProducts ?? 0 }} produit{{ (store.totalProducts ?? 0) > 1 ? 's' : '' }}
          </p>
        </mat-card-content>
      </mat-card>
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
