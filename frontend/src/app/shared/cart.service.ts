import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse } from './types';

export interface CartItemDto {
  id: string;
  productId: string;
  variantId?: string;
  quantity: number;
  productName: string;
  sku?: string;
  unitPrice: number;
  lineTotal: number;
}

export interface CartRequest {
  productId: string;
  variantId?: string;
  quantity: number;
}

@Injectable({ providedIn: 'root' })
export class CartService {
  private http = inject(HttpClient);

  getCart(): Observable<CartItemDto[]> {
    return this.http.get<ApiResponse<CartItemDto[]>>(apiUrl('/v1/cart')).pipe(map(resp => unwrap(resp)));
  }

  addOrIncrement(item: CartRequest): Observable<CartItemDto> {
    return this.http.post<ApiResponse<CartItemDto>>(apiUrl('/v1/cart/items'), item).pipe(map(resp => unwrap(resp)));
  }

  updateQuantity(itemId: string, quantity: number): Observable<void> {
    const p = new HttpParams().set('quantity', String(quantity));
    return this.http
      .patch<ApiResponse<void>>(apiUrl(`/v1/cart/items/${itemId}`), null, { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  remove(itemId: string): Observable<void> {
    return this.http.delete<ApiResponse<void>>(apiUrl(`/v1/cart/items/${itemId}`)).pipe(map(resp => unwrap(resp)));
  }

  clear(): Observable<void> {
    return this.http.delete<ApiResponse<void>>(apiUrl('/v1/cart')).pipe(map(resp => unwrap(resp)));
  }
}
