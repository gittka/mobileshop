import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse } from './types';

export interface ConversationDto {
  id: string;
  customerId?: string;
  storeId?: string;
  orderId?: string;
  subject?: string;
  unreadCount?: number;
  createdAt?: string;
  updatedAt?: string;
}

export interface MessageDto {
  id: string;
  conversationId: string;
  senderId: string;
  senderType?: string; // 'CUSTOMER' | 'STORE'
  content: string;
  isRead?: boolean;
  createdAt?: string;
}

@Injectable({ providedIn: 'root' })
export class MessagingService {
  private http = inject(HttpClient);

  // ===== Customer side =====
  myConversations(): Observable<ConversationDto[]> {
    return this.http
      .get<ApiResponse<ConversationDto[]>>(apiUrl('/v1/conversations'))
      .pipe(map(resp => unwrap(resp)));
  }

  /** Create-or-resume a conversation with a store (optionally tied to an order). */
  createConversation(storeId: string, subject?: string, orderId?: string): Observable<ConversationDto> {
    const body: { subject?: string; orderId?: string } = {};
    if (subject) body.subject = subject;
    if (orderId) body.orderId = orderId;
    return this.http
      .post<ApiResponse<ConversationDto>>(apiUrl(`/v1/conversations/${storeId}`), body)
      .pipe(map(resp => unwrap(resp)));
  }

  messages(conversationId: string): Observable<MessageDto[]> {
    return this.http
      .get<ApiResponse<MessageDto[]>>(apiUrl(`/v1/messages/conversation/${conversationId}`))
      .pipe(map(resp => unwrap(resp)));
  }

  sendMessage(conversationId: string, content: string): Observable<MessageDto> {
    return this.http
      .post<ApiResponse<MessageDto>>(apiUrl('/v1/messages'), { conversationId, content })
      .pipe(map(resp => unwrap(resp)));
  }

  markRead(conversationId: string): Observable<void> {
    return this.http
      .post<ApiResponse<void>>(apiUrl(`/v1/conversations/${conversationId}/read`), null)
      .pipe(map(resp => unwrap(resp)));
  }

  // ===== Seller side =====
  sellerConversations(): Observable<ConversationDto[]> {
    return this.http
      .get<ApiResponse<ConversationDto[]>>(apiUrl('/v1/seller/conversations'))
      .pipe(map(resp => unwrap(resp)));
  }

  sellerMessages(conversationId: string): Observable<MessageDto[]> {
    return this.http
      .get<ApiResponse<MessageDto[]>>(apiUrl(`/v1/seller/conversations/${conversationId}/messages`))
      .pipe(map(resp => unwrap(resp)));
  }

  sellerReply(conversationId: string, content: string): Observable<MessageDto> {
    return this.http
      .post<ApiResponse<MessageDto>>(apiUrl('/v1/seller/conversations/messages'), { conversationId, content })
      .pipe(map(resp => unwrap(resp)));
  }

  sellerMarkRead(conversationId: string): Observable<void> {
    return this.http
      .post<ApiResponse<void>>(apiUrl(`/v1/seller/conversations/${conversationId}/read`), null)
      .pipe(map(resp => unwrap(resp)));
  }
}
