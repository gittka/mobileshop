import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse } from './types';

/**
 * Spring Data `Page<T>` serialisation (NOT the custom PageResponse envelope).
 * The review endpoints return `ApiResponse<Page<ReviewDto>>`, so the data
 * payload is a Spring page with `content` plus Spring-specific bookkeeping.
 */
export interface SpringPage<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number?: number;
  size?: number;
  numberOfElements?: number;
  first?: boolean;
  last?: boolean;
  empty?: boolean;
}

export interface ReviewDto {
  id: string;
  customerId?: string;
  productId: string;
  storeId: string;
  orderId?: string;
  rating: number;
  title?: string;
  content: string;
  visible: boolean;
  flagCount: number;
  createdAt?: string;
  updatedAt?: string;
  productName?: string;
  storeName?: string;
}

export interface ProductReviewStatsDto {
  productId?: string;
  reviewCount: number;
  averageRating: number;
  ratingDistribution: number[]; // index 0 = 1 star ... index 4 = 5 stars
}

export interface CreateReviewRequest {
  productId: string;
  storeId: string;
  orderId?: string;
  rating: number; // 1..5
  title?: string;
  content: string;
  flagReason?: string;
}

@Injectable({ providedIn: 'root' })
export class ReviewService {
  private http = inject(HttpClient);

  /** Create or replace the caller's review for a product (proof-of-purchase enforced). */
  createReview(req: CreateReviewRequest): Observable<ReviewDto> {
    return this.http.post<ApiResponse<ReviewDto>>(apiUrl('/v1/reviews'), req).pipe(map(resp => unwrap(resp)));
  }

  byProduct(productId: string, page = 0, size = 20): Observable<SpringPage<ReviewDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<SpringPage<ReviewDto>>>(apiUrl(`/v1/reviews/product/${productId}`), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  productStats(productId: string): Observable<ProductReviewStatsDto> {
    return this.http
      .get<ApiResponse<ProductReviewStatsDto>>(apiUrl(`/v1/reviews/product/${productId}/stats`))
      .pipe(map(resp => unwrap(resp)));
  }

  byStore(storeId: string, page = 0, size = 20): Observable<SpringPage<ReviewDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<SpringPage<ReviewDto>>>(apiUrl(`/v1/reviews/store/${storeId}`), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  storeStats(storeId: string): Observable<ProductReviewStatsDto> {
    return this.http
      .get<ApiResponse<ProductReviewStatsDto>>(apiUrl(`/v1/reviews/store/${storeId}/stats`))
      .pipe(map(resp => unwrap(resp)));
  }

  mine(page = 0, size = 20): Observable<SpringPage<ReviewDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<SpringPage<ReviewDto>>>(apiUrl('/v1/reviews/customer'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  // ===== Seller moderation =====
  moderate(reviewId: string, visible: boolean, flag: boolean): Observable<ReviewDto> {
    const p = new HttpParams().set('visible', String(visible)).set('flag', String(flag));
    return this.http
      .post<ApiResponse<ReviewDto>>(apiUrl(`/v1/seller/reviews/${reviewId}/moderate`), null, { params: p })
      .pipe(map(resp => unwrap(resp)));
  }
}
