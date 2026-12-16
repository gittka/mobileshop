import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse, PageResponse } from './types';

export interface NotificationDto {
  id: number;
  type: string;
  title: string;
  body: string;
  link?: string;
  relatedOrderId?: string;
  relatedStoreId?: string;
  attributes?: Record<string, unknown>;
  read: boolean;
  readAt?: string;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private http = inject(HttpClient);

  /** All notifications, most recent first. */
  myNotifications(page = 0, size = 20): Observable<PageResponse<NotificationDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<NotificationDto>>>(apiUrl('/v1/notifications'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  myUnreadNotifications(page = 0, size = 20): Observable<PageResponse<NotificationDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<NotificationDto>>>(apiUrl('/v1/notifications/unread'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  unreadCount(): Observable<number> {
    return this.http
      .get<ApiResponse<number>>(apiUrl('/v1/notifications/unread-count'))
      .pipe(map(resp => unwrap(resp)));
  }

  markAsRead(id: number): Observable<void> {
    return this.http
      .post<ApiResponse<void>>(apiUrl(`/v1/notifications/${id}/read`), null)
      .pipe(map(resp => unwrap(resp)));
  }

  markAllRead(): Observable<void> {
    return this.http
      .post<ApiResponse<void>>(apiUrl('/v1/notifications/read-all'), null)
      .pipe(map(resp => unwrap(resp)));
  }
}
