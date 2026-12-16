import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse } from './types';

export interface OrderPaymentDto {
  id: string;
  orderId: string;
  amount: number;
  currency?: string;
}

export interface PaymentDto {
  id: number;
  merchantRef?: string;
  amount: number;
  currency?: string;
  status: string; // PENDING | COMPLETED | FAILED
  providerTransactionId?: string;
  orders?: OrderPaymentDto[];
  customerNote?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface CreatePaymentRequest {
  storeId: string;
  orders: { orderId: string; paymentAmount?: number }[];
  amount: number;
  currency?: string;
  customerNote?: string;
}

@Injectable({ providedIn: 'root' })
export class PaymentService {
  private http = inject(HttpClient);

  createPayment(req: CreatePaymentRequest): Observable<PaymentDto> {
    return this.http.post<ApiResponse<PaymentDto>>(apiUrl('/v1/payments'), req).pipe(map(resp => unwrap(resp)));
  }

  myPayments(): Observable<PaymentDto[]> {
    return this.http.get<ApiResponse<PaymentDto[]>>(apiUrl('/v1/payments')).pipe(map(resp => unwrap(resp)));
  }

  getPayment(id: number): Observable<PaymentDto> {
    return this.http.get<ApiResponse<PaymentDto>>(apiUrl(`/v1/payments/${id}`)).pipe(map(resp => unwrap(resp)));
  }

  /** DEMO ONLY — mark a pending payment as completed (never a real charge). */
  simulateComplete(id: number, method?: string): Observable<PaymentDto> {
    const p = method ? new HttpParams().set('method', method) : undefined;
    return this.http
      .post<ApiResponse<PaymentDto>>(apiUrl(`/v1/payments/${id}/simulate-complete`), null, { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  /** DEMO ONLY — mark a pending payment as failed (e.g. declined card). */
  simulateFail(id: number, reason?: string): Observable<PaymentDto> {
    const p = reason ? new HttpParams().set('reason', reason) : undefined;
    return this.http
      .post<ApiResponse<PaymentDto>>(apiUrl(`/v1/payments/${id}/simulate-fail`), null, { params: p })
      .pipe(map(resp => unwrap(resp)));
  }
}
