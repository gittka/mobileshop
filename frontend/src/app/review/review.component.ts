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
    <div class="max-w-[800px] mx-auto space-y-6">
      <h1 class="text-2xl md:text-3xl font-extrabold tracking-tight text-slate-900">Avis</h1>

      <div class="bg-white rounded-2xl border border-slate-200 shadow-sm p-5 sm:p-6" *ngIf="stats()">
        <div class="flex flex-col sm:flex-row items-center gap-6">
          <div class="text-center shrink-0">
            <div class="text-5xl font-extrabold text-slate-900">{{ stats()!.averageRating.toFixed(1) }}</div>
            <app-rating [value]="stats()!.averageRating"></app-rating>
            <div class="text-sm text-slate-500 mt-1">{{ stats()!.reviewCount }} avis</div>
          </div>
          <div class="flex-1 w-full space-y-1.5">
            <div class="flex items-center gap-2.5 text-sm text-slate-600" *ngFor="let n of dist()">
              <span class="w-4 text-right font-medium">{{ n.stars }}★</span>
              <div class="flex-1 h-2 bg-slate-100 rounded-full overflow-hidden"><div class="h-full bg-amber-400 rounded-full" [style.width.%]="n.pct"></div></div>
              <span class="w-8 text-xs text-slate-400">{{ n.pct }}%</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Form -->
      <div class="bg-white rounded-2xl border border-slate-200 shadow-sm p-5" *ngIf="!loading()">
        <div class="text-sm font-semibold text-slate-500 uppercase tracking-wider mb-3">Laisser un avis</div>
        <app-rating [value]="rating" [interactive]="true" (ratingChange)="rating = $event" [size]="1.5"></app-rating>
        <mat-form-field appearance="outline" class="w-full mt-3">
          <mat-label>Votre commentaire</mat-label>
          <textarea matInput [(ngModel)]="comment" rows="3" placeholder="Partagez votre expérience…"></textarea>
        </mat-form-field>
        <button mat-flat-button color="primary" class="h-11 text-sm font-bold uppercase tracking-wider shadow-md" [disabled]="!rating || !comment.trim() || submitting()" (click)="submit()">
          <mat-spinner *ngIf="submitting()" diameter="18" class="mr-2 inline-block"></mat-spinner>
          Publier
        </button>
      </div>

      <!-- List -->
      <div class="space-y-3">
        <div class="bg-white rounded-2xl border border-slate-200 shadow-sm p-5" *ngFor="let r of reviews().content">
          <div class="flex items-center gap-2.5">
            <app-rating [value]="r.rating" [size]="1"></app-rating>
            <span *ngIf="r.orderId" class="text-xs bg-emerald-100 text-emerald-800 rounded-full px-2.5 py-0.5 font-semibold">Achat vérifié</span>
            <span class="text-xs text-slate-400 ml-auto">{{ r.createdAt | date:'short' }}</span>
          </div>
          <div class="font-semibold text-slate-900 mt-2.5">{{ r.title || r.productName }}</div>
          <p class="text-sm text-slate-600 mt-1.5 leading-relaxed">{{ r.content }}</p>
        </div>
        <app-empty-state *ngIf="!reviews().content.length && !loading()" icon="star" title="Aucun avis" description="Soyez le premier à donner votre avis."></app-empty-state>
      </div>
      <div *ngIf="loading()" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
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
