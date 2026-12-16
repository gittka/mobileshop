import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { apiUrl, unwrap } from './http.util';
import { ApiResponse, PageResponse } from './types';

export interface BrandSummary {
  id: string;
  name: string;
  logoUrl?: string;
}

export interface CategoryDto {
  id: string;
  name: string;
  slug: string;
  description?: string;
  parentId?: string;
  imageUrl?: string;
  isActive?: boolean;
  sortOrder?: number;
}

export interface CategoryTreeDto extends CategoryDto {
  children?: CategoryTreeDto[];
}

export interface ProductVariantDto {
  id: string;
  name: string;
  sku?: string;
  price: number;
  compareAtPrice?: number;
  costPrice?: number;
  inventoryQuantity?: number;
  inventoryPolicy?: string;
  isDefault?: boolean;
  status?: string;
}

export interface ProductImageDto {
  id: string;
  url: string;
  altText?: string;
  position?: number;
  isMain?: boolean;
}

export interface ProductDto {
  id: string;
  storeId: string;
  category?: CategoryDto;
  brand?: BrandSummary;
  name: string;
  slug?: string;
  description?: string;
  shortDescription?: string;
  sku?: string;
  status?: string;
  visibility?: string;
  basePrice: number;
  compareAtPrice?: number;
  currency?: string;
  trackInventory?: boolean;
  totalStock?: number;
  variants?: ProductVariantDto[];
  images?: ProductImageDto[];
  attributes?: unknown[];
  createdAt?: string;
  updatedAt?: string;
}

export interface ProductQuery {
  q?: string;
  storeId?: string;
  categoryId?: string;
  brandId?: string;
  minPrice?: number;
  maxPrice?: number;
  status?: string;
  page?: number;
  size?: number;
}

export interface ProductListParams {
  q?: string;
  categoryId?: string;
  minPrice?: number;
  maxPrice?: number;
  page?: number;
  size?: number;
  /** Spring Pageable sort, e.g. "basePrice,desc". */
  sort?: string;
}

/** Seller-facing create payload (subset the console supports). */
export interface CreateProductRequest {
  storeId: string;
  categoryId: string;
  name: string;
  description?: string;
  shortDescription?: string;
  status?: 'DRAFT' | 'ACTIVE' | 'INACTIVE';
  basePrice: number;
  compareAtPrice?: number;
  currency?: string;
  trackInventory: boolean;
  images?: { url: string; altText?: string; position?: number; isMain?: boolean }[];
}

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private http = inject(HttpClient);

  /** Public catalog list, paged + filterable (envelope -> data.content). */
  listProducts(params: ProductListParams = {}): Observable<PageResponse<ProductDto>> {
    const httpParams = this.buildParams(params);
    return this.http
      .get<ApiResponse<PageResponse<ProductDto>>>(apiUrl('/v1/products'), { params: httpParams })
      .pipe(map(resp => unwrap(resp)));
  }

  /** Bare ProductDto (NO envelope) — the single documented exception. */
  getProduct(id: string): Observable<ProductDto> {
    return this.http.get<ProductDto>(apiUrl(`/v1/products/${id}`));
  }

  productsByStore(storeId: string, size = 50): Observable<PageResponse<ProductDto>> {
    const p = new HttpParams().set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<ProductDto>>>(apiUrl(`/v1/products/by-store/${storeId}`), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  categoryTree(): Observable<CategoryTreeDto[]> {
    return this.http
      .get<ApiResponse<CategoryTreeDto[]>>(apiUrl('/v1/categories/tree'))
      .pipe(map(resp => unwrap(resp)));
  }

  categories(size = 24): Observable<PageResponse<CategoryDto>> {
    const p = new HttpParams().set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<CategoryDto>>>(apiUrl('/v1/categories'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  // ===== Seller =====
  /** All products (any status) of the caller's stores. */
  myProducts(page = 0, size = 50): Observable<PageResponse<ProductDto>> {
    const p = new HttpParams().set('page', String(page)).set('size', String(size));
    return this.http
      .get<ApiResponse<PageResponse<ProductDto>>>(apiUrl('/v1/products/seller'), { params: p })
      .pipe(map(resp => unwrap(resp)));
  }

  createProduct(req: CreateProductRequest): Observable<ProductDto> {
    return this.http
      .post<ApiResponse<ProductDto>>(apiUrl('/v1/products'), req)
      .pipe(map(resp => unwrap(resp)));
  }

  archiveProduct(id: string): Observable<ProductDto> {
    return this.http
      .delete<ApiResponse<ProductDto>>(apiUrl(`/v1/products/${id}`))
      .pipe(map(resp => unwrap(resp)));
  }

  private buildParams(p: ProductListParams): HttpParams {
    let params = new HttpParams();
    if (p.q) params = params.set('q', p.q);
    if (p.categoryId) params = params.set('categoryId', p.categoryId);
    if (p.minPrice !== undefined && p.minPrice !== null) params = params.set('minPrice', String(p.minPrice));
    if (p.maxPrice !== undefined && p.maxPrice !== null) params = params.set('maxPrice', String(p.maxPrice));
    params = params.set('size', String(p.size ?? 20));
    params = params.set('page', String(p.page ?? 0));
    if (p.sort) params = params.set('sort', p.sort);
    return params;
  }
}
