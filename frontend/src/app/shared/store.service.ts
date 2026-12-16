import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse, PageResponse } from './types';

export type StoreStatus = 'PENDING' | 'ACTIVE' | 'SUSPENDED' | 'REJECTED' | 'CLOSED';

export interface StoreDto {
  id: string;
  ownerId?: string;
  name: string;
  slug?: string;
  description?: string;
  logoUrl?: string;
  bannerUrl?: string;
  email?: string;
  phone?: string;
  website?: string;
  city?: string;
  country?: string;
  status?: StoreStatus | string;
  isActive?: boolean;
  ratingAverage?: number;
  ratingCount?: number;
  totalSales?: number;
  totalProducts?: number;
  followersCount?: number;
  rejectionReason?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface CreateStoreRequest {
  name: string;
  description?: string;
  logoUrl?: string;
  bannerUrl?: string;
  email?: string;
  phone?: string;
  website?: string;
  addressLine1?: string;
  addressLine2?: string;
  city?: string;
  stateProvince?: string;
  postalCode?: string;
  country?: string;
  countryCode?: string;
}

@Injectable({ providedIn: 'root' })
export class StoreService {
  private http = inject(HttpClient);

  /** Public store discovery, paged + optional free-text. */
  listStores(q?: string, page = 0, size = 24): Observable<PageResponse<StoreDto>> {
    let p = new HttpParams().set('page', String(page)).set('size', String(size));
    if (q) p = p.set('q', q);
    return this.http
      .get<ApiResponse<PageResponse<StoreDto>>>(apiUrl('/v1/stores'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  getStore(id: string): Observable<StoreDto> {
    return this.http.get<ApiResponse<StoreDto>>(apiUrl(`/v1/stores/${id}`)).pipe(map(resp => unwrap(resp)));
  }

  topRatedStores(page = 0, size = 8): Observable<PageResponse<StoreDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<StoreDto>>>(apiUrl('/v1/stores/top-rated'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  newestStores(page = 0, size = 8): Observable<PageResponse<StoreDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<StoreDto>>>(apiUrl('/v1/stores/newest'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  // ===== Seller =====
  createStore(req: CreateStoreRequest): Observable<StoreDto> {
    return this.http.post<ApiResponse<StoreDto>>(apiUrl('/v1/stores'), req).pipe(map(resp => unwrap(resp)));
  }

  myStores(page = 0, size = 50): Observable<PageResponse<StoreDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<StoreDto>>>(apiUrl('/v1/stores/my'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }
}
