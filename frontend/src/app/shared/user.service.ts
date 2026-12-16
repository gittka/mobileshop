import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse } from './types';

export type AddressType = 'SHIPPING' | 'BILLING' | 'BOTH';

export interface UserProfileDto {
  id?: string;
  userId?: string;
  displayName?: string;
  avatarUrl?: string;
  bio?: string;
  phoneNumber?: string;
  dateOfBirth?: string;
  gender?: string;
  website?: string;
  socialLinks?: string;
  isPublic?: boolean;
  showEmail?: boolean;
  showPhone?: boolean;
}

export interface AddressDto {
  id?: string;
  userId?: string;
  addressType: AddressType;
  label?: string;
  fullName: string;
  phoneNumber?: string;
  addressLine1: string;
  addressLine2?: string;
  city: string;
  stateProvince: string;
  postalCode: string;
  country: string;
  countryCode?: string;
  isDefault?: boolean;
  instructions?: string;
}

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);

  getProfile(): Observable<UserProfileDto> {
    return this.http.get<ApiResponse<UserProfileDto>>(apiUrl('/v1/users/me/profile')).pipe(map(resp => unwrap(resp)));
  }

  updateProfile(profile: UserProfileDto): Observable<UserProfileDto> {
    return this.http
      .put<ApiResponse<UserProfileDto>>(apiUrl('/v1/users/me/profile'), profile)
      .pipe(map(resp => unwrap(resp)));
  }

  // ===== Addresses =====
  getAddresses(): Observable<AddressDto[]> {
    return this.http.get<ApiResponse<AddressDto[]>>(apiUrl('/v1/users/me/addresses')).pipe(map(resp => unwrap(resp)));
  }

  getDefaultAddress(type: AddressType = 'SHIPPING'): Observable<AddressDto> {
    const p = `?type=${type}`;
    return this.http
      .get<ApiResponse<AddressDto>>(apiUrl(`/v1/users/me/addresses/default${p}`))
      .pipe(map(resp => unwrap(resp)));
  }

  createAddress(address: AddressDto): Observable<AddressDto> {
    return this.http
      .post<ApiResponse<AddressDto>>(apiUrl('/v1/users/me/addresses'), address)
      .pipe(map(resp => unwrap(resp)));
  }

  updateAddress(id: string, address: AddressDto): Observable<AddressDto> {
    return this.http
      .put<ApiResponse<AddressDto>>(apiUrl(`/v1/users/me/addresses/${id}`), address)
      .pipe(map(resp => unwrap(resp)));
  }

  deleteAddress(id: string): Observable<void> {
    return this.http
      .delete<ApiResponse<void>>(apiUrl(`/v1/users/me/addresses/${id}`))
      .pipe(map(resp => unwrap(resp)));
  }

  setDefaultAddress(id: string): Observable<AddressDto> {
    return this.http
      .put<ApiResponse<AddressDto>>(apiUrl(`/v1/users/me/addresses/${id}/default`), null)
      .pipe(map(resp => unwrap(resp)));
  }
}
