import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse } from './types';

export interface OrderItemDto {
  id: string;
  productId: string;
  variantId?: string;
  quantity: number;
  priceAtPurchase: number;
  productName: string;
  sku?: string;
}

export interface OrderDto {
  id: string;
  customerId: string;
  storeId: string;
  status: string;
  totalAmount: number;
  currency?: string;
  shippingAddressId?: string;
  billingAddressId?: string;
  items: OrderItemDto[];
  createdAt: string;
  updatedAt: string;
}

export interface OrderItemRequest {
  productId: string;
  /** Optional — when null the order service prices the item from the base price. */
  variantId?: string | null;
  quantity: number;
}

export interface CreateOrderRequest {
  storeId: string;
  items: OrderItemRequest[];
  shippingAddressId?: string;
  billingAddressId?: string;
}

@Injectable({ providedIn: 'root' })
export class OrderService {
  private http = inject(HttpClient);

  createOrder(req: CreateOrderRequest): Observable<OrderDto> {
    return this.http.post<ApiResponse<OrderDto>>(apiUrl('/v1/orders'), req).pipe(map(resp => unwrap(resp)));
  }

  myOrders(): Observable<OrderDto[]> {
    return this.http.get<ApiResponse<OrderDto[]>>(apiUrl('/v1/orders')).pipe(map(resp => unwrap(resp)));
  }

  getOrder(id: string): Observable<OrderDto> {
    return this.http.get<ApiResponse<OrderDto>>(apiUrl(`/v1/orders/${id}`)).pipe(map(resp => unwrap(resp)));
  }

  cancelOrder(id: string): Observable<OrderDto> {
    return this.http.post<ApiResponse<OrderDto>>(apiUrl(`/v1/orders/${id}/cancel`), null).pipe(map(resp => unwrap(resp)));
  }

  // ===== Seller =====
  sellerOrders(): Observable<OrderDto[]> {
    return this.http.get<ApiResponse<OrderDto[]>>(apiUrl('/v1/seller/orders')).pipe(map(resp => unwrap(resp)));
  }

  /** Status transitions: PENDING -> CONFIRMED -> SHIPPED -> DELIVERED. */
  updateSellerOrderStatus(id: string, status: string): Observable<OrderDto> {
    const p = new HttpParams().set('status', status);
    return this.http
      .post<ApiResponse<OrderDto>>(apiUrl(`/v1/seller/orders/${id}/status`), null, { params: p })
      .pipe(map(resp => unwrap(resp)));
  }
}
