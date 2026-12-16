import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse, PageResponse } from './types';

export interface StoreViewDto {
  id: string;
  ownerId?: string;
  name: string;
  slug?: string;
  status?: string;
  isActive?: boolean;
  rejectionReason?: string;
  ratingAverage?: number;
  ratingCount?: number;
  totalSales?: number;
  totalProducts?: number;
  createdAt?: string;
}

export interface PlatformStatsDto {
  storeStatusCounts: Record<string, number>;
  totalUnitsSold: number;
}

export interface AuditLogDto {
  id: number;
  entityType?: string;
  entityId?: string;
  action?: string;
  actorId?: string;
  detail?: string;
  createdAt?: string;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private http = inject(HttpClient);

  dashboardStats(): Observable<PlatformStatsDto> {
    return this.http
      .get<ApiResponse<PlatformStatsDto>>(apiUrl('/v1/admin/dashboard/stats'))
      .pipe(map(resp => unwrap(resp)));
  }

  // ===== Store moderation =====
  storeQueue(page = 0, size = 50): Observable<PageResponse<StoreViewDto>> {
    return this.adminStoresPage('/v1/admin/stores/queue', page, size);
  }

  allStores(page = 0, size = 50): Observable<PageResponse<StoreViewDto>> {
    return this.adminStoresPage('/v1/admin/stores', page, size);
  }

  storesByStatus(status: string, page = 0, size = 50): Observable<PageResponse<StoreViewDto>> {
    return this.adminStoresPage(`/v1/admin/stores/status/${status}`, page, size);
  }

  private adminStoresPage(path: string, page: number, size: number): Observable<PageResponse<StoreViewDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<StoreViewDto>>>(apiUrl(path), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  approve(storeId: string): Observable<StoreViewDto> {
    return this.http
      .post<ApiResponse<StoreViewDto>>(apiUrl(`/v1/admin/stores/${storeId}/approve`), null)
      .pipe(map(resp => unwrap(resp)));
  }

  reject(storeId: string, reason: string): Observable<StoreViewDto> {
    return this.http
      .post<ApiResponse<StoreViewDto>>(apiUrl(`/v1/admin/stores/${storeId}/reject`), { reason })
      .pipe(map(resp => unwrap(resp)));
  }

  suspend(storeId: string): Observable<StoreViewDto> {
    return this.http
      .post<ApiResponse<StoreViewDto>>(apiUrl(`/v1/admin/stores/${storeId}/suspend`), null)
      .pipe(map(resp => unwrap(resp)));
  }

  activate(storeId: string): Observable<StoreViewDto> {
    return this.http
      .post<ApiResponse<StoreViewDto>>(apiUrl(`/v1/admin/stores/${storeId}/activate`), null)
      .pipe(map(resp => unwrap(resp)));
  }

  // ===== Audit trail (read-only) =====
  audit(page = 0, size = 50): Observable<PageResponse<AuditLogDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<AuditLogDto>>>(apiUrl('/v1/admin/audit'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  auditForStore(storeId: string, page = 0, size = 50): Observable<PageResponse<AuditLogDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<AuditLogDto>>>(apiUrl(`/v1/admin/audit/store/${storeId}`), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }
}
