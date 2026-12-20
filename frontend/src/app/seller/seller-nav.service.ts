import { Injectable, signal } from '@angular/core';

export type SellerTab = 'overview' | 'stores' | 'products' | 'orders' | 'messages';

/** Shared navigation state for the seller workspace (tabs + quick actions). */
@Injectable({ providedIn: 'root' })
export class SellerNavService {
  readonly tab = signal<SellerTab>('overview');

  navigate(tab: SellerTab): void {
    this.tab.set(tab);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}
