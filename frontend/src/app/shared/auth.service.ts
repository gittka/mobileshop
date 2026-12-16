import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map, tap } from 'rxjs';
import { Router } from '@angular/router';
import { ApiResponse } from './types';

const BASE = 'http://localhost:8080';

export interface LoginRequest {
  email: string;
  password: string;
  rememberMe?: boolean;
}

export interface RegisterRequest {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone?: string;
}

export interface AuthUser {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  phone?: string;
  avatarUrl?: string;
  roles: string[]; // 'ADMIN' | 'SELLER' | 'CUSTOMER'
  emailVerified: boolean;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  accessTokenExpiresIn: number;
  tokenType: string;
  user: AuthUser;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private accessToken = '';
  private refreshToken = '';
  private user: AuthUser | null = null;

  isAuthenticated(): boolean {
    return !!this.accessToken;
  }

  getAccessToken(): string {
    return this.accessToken;
  }

  getUser(): AuthUser | null {
    return this.user;
  }

  getRoles(): string[] {
    return this.user?.roles ?? [];
  }

  hasRole(...roles: string[]): boolean {
    return this.user ? this.user.roles.some(r => roles.includes(r)) : false;
  }

  isSellerOrAdmin(): boolean {
    return this.hasRole('SELLER', 'ADMIN', 'SUPER_ADMIN');
  }

  isAdmin(): boolean {
    return this.hasRole('ADMIN', 'SUPER_ADMIN');
  }

  setSession(accessToken: string, refreshToken: string, user: AuthUser): void {
    this.accessToken = accessToken;
    this.refreshToken = refreshToken;
    this.user = user;
  }

  private applySession(resp: AuthResponse): void {
    this.setSession(resp.accessToken, resp.refreshToken, resp.user);
  }

  /** Login: backend wraps the AuthResponse in an ApiResponse envelope. */
  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<ApiResponse<AuthResponse>>(`${BASE}/api/v1/auth/login`, request).pipe(
      map(resp => {
        this.applySession(resp.data);
        return resp.data;
      })
    );
  }

  /** Register: returns the AuthResponse envelope; caller then logs in. */
  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http
      .post<ApiResponse<AuthResponse>>(`${BASE}/api/v1/auth/register`, request)
      .pipe(map(resp => resp.data));
  }

  refreshAccessToken(): Observable<AuthResponse> {
    return this.http
      .post<ApiResponse<AuthResponse>>(`${BASE}/api/v1/auth/refresh`, { refreshToken: this.refreshToken })
      .pipe(
        map(resp => {
          this.applySession(resp.data);
          return resp.data;
        })
      );
  }

  logout(): void {
    this.accessToken = '';
    this.refreshToken = '';
    this.user = null;
    this.router.navigate(['/auth/login']);
  }

  getAuthHeaders(): { [key: string]: string } {
    return { Authorization: `Bearer ${this.accessToken}` };
  }
}
