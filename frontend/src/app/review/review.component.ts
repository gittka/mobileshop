import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ReviewService, ReviewDto, SpringPage, ProductReviewStatsDto } from '../shared/review.service';
import { CatalogService, ProductDto } from '../shared/catalog.service';
import { SnackbarService } from '../shared/snackbar.service';
import { errText } from '../shared/http.util';
import { RatingStars } from '../shared/ui/rating.component';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';

@Component({
  selector: 'app-review-section',
  standalone: true,
  imports: [CommonModule, FormsModule, MatCardModule, MatButtonModule, MatProgressSpinnerModule, MatFormFieldModule, MatInputModule, RatingStars, EmptyStateComponent],
  template: `
    <div class="space-y-4">
      <h1 class="text-2xl font-bold">Avis</h1>

      <div class="flex items-center gap-6" *ngIf="stats()">
        <div class="text-center">
          <div class="text-4xl font-bold">{{ stats()!.averageRating.toFixed(1) }}</div>
          <app-rating [value]="stats()!.averageRating"></app-rating>
          <div class="text-sm text-gray-500">{{ stats()!.reviewCount }} avis</div>
        </div>
        <div class="space-y-1">
          <div class="flex items-center gap-2 text-sm" *ngFor="let n of dist()">
            <span class="w-4">{{ n.stars }}★</span>
            <div class="flex-1 h-2 bg-slate-100 rounded"><div class="h-2 bg-amber-400 rounded" [style.width.%]="n.pct"></div></div>
          </div>
        </div>
      </div>

      <!-- Form -->
      <mat-card class="p-4" *ngIf="!loading()">
        <div class="font-semibold mb-3">Laisser un avis</div>
        <app-rating [value]="rating" [interactive]="true" (ratingChange)="rating = $event" [size]="1.4"></app-rating>
        <mat-form-field appearance="outline" class="w-full mt-2">
          <mat-label>Votre commentaire</mat-label>
          <textarea matInput [(ngModel)]="comment" rows="3"></textarea>
        </mat-form-field>
        <button mat-flat-button color="primary" [disabled]="!rating || !comment.trim() || submitting()" (click)="submit()">
          <mat-spinner *ngIf="submitting()" diameter="18" class="mr-2 inline-block"></mat-spinner>
          Publier
        </button>
      </mat-card>

      <!-- List -->
      <div class="space-y-3">
        <mat-card class="p-4" *ngFor="let r of reviews().content">
          <div class="flex items-center gap-2">
            <app-rating [value]="r.rating" [size]="0.9"></app-rating>
            <span *ngIf="r.orderId" class="text-xs bg-emerald-100 text-emerald-700 rounded px-2 py-0.5">Achat vérifié</span>
            <span class="text-xs text-gray-400 ml-auto">{{ r.createdAt | date:'short' }}</span>
          </div>
          <div class="font-medium mt-1">{{ r.title || r.productName }}</div>
          <p class="text-sm text-gray-600 mt-1">{{ r.content }}</p>
        </mat-card>
        <app-empty-state *ngIf="!reviews().content.length && !loading()" icon="star" title="Aucun avis" description="Soyez le premier à donner votre avis."></app-empty-state>
      </div>
      <mat-spinner *ngIf="loading()" class="mx-auto block"></mat-spinner>
    </div>
  `
})
export class ReviewSectionComponent implements OnInit {
  private reviewService = inject(ReviewService);
  private catalogService = inject(CatalogService);
  private route = inject(ActivatedRoute);
  private snackbar = inject(SnackbarService);

  loading = signal(true);
  product = signal<ProductDto | null>(null);
  storeId = signal('');
  orderId = signal('');
  stats = signal<ProductReviewStatsDto | null>(null);
  reviews = signal<SpringPage<ReviewDto>>({ content: [], totalElements: 0, totalPages: 0 });
  rating = 0;
  comment = '';
  submitting = signal(false);

  ngOnInit(): void {
    const pid = this.route.snapshot.paramMap.get('productId')!;
    const qp = this.route.snapshot.queryParams;
    if (qp['orderId']) this.orderId.set(qp['orderId']);
    this.catalogService.getProduct(pid).subscribe({
      next: p => { this.product.set(p); this.storeId.set(p.storeId); this.loading.set(false); },
      error: e => { this.loading.set(false); this.snackbar.error(errText(e)); }
    });
    this.reviewService.byProduct(pid, 0, 20).subscribe({ next: pg => this.reviews.set(pg), error: () => {} });
    this.reviewService.productStats(pid).subscribe({ next: s => this.stats.set(s), error: () => {} });
  }

  dist(): { stars: number; pct: number }[] {
    const d = this.stats()?.ratingDistribution || [];
    const total = this.stats()?.reviewCount || 1;
    return [5,4,3,2,1].map(s => ({ stars: s, pct: Math.round(((d[s-1] || 0) / total) * 100) }));
  }

  submit(): void {
    const p = this.product(); if (!p) return;
    this.submitting.set(true);
    this.reviewService.createReview({
      productId: p.id, storeId: this.storeId(), orderId: this.orderId() || undefined,
      rating: this.rating, content: this.comment.trim()
    }).subscribe({
      next: () => { this.submitting.set(false); this.rating = 0; this.comment = ''; this.snackbar.success('Merci pour votre avis !'); },
      error: e => { this.submitting.set(false); this.snackbar.error(errText(e, 'Avis non publié.')); }
    });
  }
}
