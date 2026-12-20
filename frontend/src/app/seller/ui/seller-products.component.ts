import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { CatalogService, ProductDto, CategoryTreeDto, CreateProductRequest } from '../../shared/catalog.service';
import { StoreService, StoreDto } from '../../shared/store.service';
import { SnackbarService } from '../../shared/snackbar.service';
import { errText, formatXAF } from '../../shared/http.util';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';

@Component({
  selector: 'app-seller-products',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatTableModule,
    EmptyStateComponent
  ],
  template: `
    <div class="space-y-5">
      <!-- Header bar -->
      <div class="bg-white rounded-xl border border-slate-200 shadow-xs p-4 flex flex-col lg:flex-row items-start justify-between gap-4">
        <div class="flex items-center gap-3">
          <mat-icon class="text-indigo-600">inventory_2</mat-icon>
          <div>
            <h3 class="font-semibold text-slate-800 text-base">Gestion des produits</h3>
            <p class="text-xs text-slate-500">Créez et archivez les produits de vos boutiques actives</p>
          </div>
        </div>
        <button mat-flat-button color="primary" class="text-xs font-medium flex items-center gap-1.5" (click)="openCreateForm()">
          <mat-icon class="text-sm">add</mat-icon> Publier un produit
        </button>
      </div>

      <!-- Create form card (compact, collapsible-ish) -->
      <div class="bg-white rounded-xl border border-slate-200 shadow-xs p-4" [class.hidden]="!showCreateForm">
        <div class="flex items-center gap-2 mb-3 border-b border-slate-100 pb-2">
          <mat-icon class="text-emerald-600">add_box</mat-icon>
          <h3 class="font-semibold text-slate-800 text-sm">Nouveau produit</h3>
        </div>
        <div class="flex flex-wrap gap-3">
          <div class="w-full sm:w-[calc(50%-0.375rem)] lg:w-[calc(33.333%-0.5rem)]">
            <label class="block text-xs font-semibold text-slate-700 mb-1">Boutique *</label>
            <mat-form-field appearance="outline" class="w-full">
              <mat-select [(ngModel)]="form.storeId" placeholder="Choisir la boutique">
                <mat-option *ngFor="let s of formStores()" [value]="s.id">{{ s.name }} ({{ s.status }})</mat-option>
              </mat-select>
            </mat-form-field>
          </div>
          <div class="w-full sm:w-[calc(50%-0.375rem)] lg:w-[calc(33.333%-0.5rem)]">
            <label class="block text-xs font-semibold text-slate-700 mb-1">Catégorie *</label>
            <mat-form-field appearance="outline" class="w-full">
              <mat-select [(ngModel)]="form.categoryId" placeholder="Choisir">
                <mat-option *ngFor="let c of flatCategories()" [value]="c.id">{{ c.name }}</mat-option>
              </mat-select>
            </mat-form-field>
          </div>
          <div class="w-full sm:w-[calc(50%-0.375rem)] lg:w-[calc(33.333%-0.5rem)]">
            <label class="block text-xs font-semibold text-slate-700 mb-1">Nom du produit *</label>
            <mat-form-field appearance="outline" class="w-full">
              <input matInput [(ngModel)]="form.name" placeholder="Ex: T-shirt en coton">
            </mat-form-field>
          </div>
          <div class="w-full sm:w-[calc(100%-0.375rem)] lg:w-[calc(66.666%-0.5rem)]">
            <label class="block text-xs font-semibold text-slate-700 mb-1">Description</label>
            <mat-form-field appearance="outline" class="w-full">
              <textarea matInput [(ngModel)]="form.description" rows="2" placeholder="Décrivez votre produit..."></textarea>
            </mat-form-field>
          </div>
          <div class="flex gap-3 w-full sm:w-[calc(50%-0.375rem)] lg:w-[calc(33.333%-0.5rem)]">
            <div class="flex-1 min-w-0">
              <label class="block text-xs font-semibold text-slate-700 mb-1">Prix de base (XAF)</label>
              <mat-form-field appearance="outline" class="w-full">
                <input matInput type="number" min="0" step="0.01" [(ngModel)]="form.basePrice" placeholder="0">
              </mat-form-field>
            </div>
            <div class="flex-1 min-w-0">
              <label class="block text-xs font-semibold text-slate-700 mb-1">Prix barré (optionnel)</label>
              <mat-form-field appearance="outline" class="w-full">
                <input matInput type="number" min="0" step="0.01" [(ngModel)]="form.compareAtPrice" placeholder="0">
              </mat-form-field>
            </div>
          </div>
          <div class="flex items-end gap-2 w-full sm:w-[calc(50%-0.375rem)] lg:w-[calc(33.333%-0.5rem)] pb-1">
            <label class="flex items-center gap-2 text-xs cursor-pointer">
              <input type="checkbox" [(ngModel)]="form.trackInventory">
              Suivre le stock
            </label>
          </div>
        </div>
        <div class="mt-3 flex justify-end gap-2">
          <button mat-stroked-button color="basic" class="text-xs" (click)="closeCreateForm()">Annuler</button>
          <button mat-flat-button color="primary" class="text-xs font-medium"
                  [disabled]="submitting || !validForm()" (click)="create()">
            <mat-spinner *ngIf="submitting" diameter="18" class="mr-2 inline-block"></mat-spinner>
            {{ submitting ? 'Publication…' : 'Publier' }}
          </button>
        </div>
      </div>

      <!-- Product table -->
      <div class="bg-white rounded-xl border border-slate-200 shadow-xs overflow-hidden">
        <div class="p-4 border-b border-slate-100 flex items-center justify-between gap-3 flex-wrap">
          <div class="flex items-center gap-3 w-full md:w-auto min-w-0">
            <mat-form-field appearance="outline" class="w-full sm:w-64 md:w-full min-w-[200px]">
              <input matInput type="search" [(ngModel)]="searchQuery" placeholder="Rechercher un produit...">
              <mat-icon matSuffix mat-button class="text-slate-400 text-sm">search</mat-icon>
            </mat-form-field>
            <mat-form-field appearance="outline" class="w-full sm:w-64 min-w-[180px]">
              <mat-select [(ngModel)]="statusFilter" placeholder="Statut">
                <mat-option value="">Tous</mat-option>
                <mat-option value="ACTIVE">Actif</mat-option>
                <mat-option value="INACTIVE">Inactif</mat-option>
                <mat-option value="DRAFT">Brouillon</mat-option>
                <mat-option value="ARCHIVED">Archivé</mat-option>
              </mat-select>
            </mat-form-field>
          </div>
          <div class="flex items-center gap-3">
            <span class="text-xs font-semibold text-slate-800">{{ filteredProducts().length }} produit(s)</span>
          </div>
        </div>

        <div class="overflow-x-auto">
          <table class="min-w-full divide-y divide-slate-100 text-sm">
            <thead class="bg-slate-50 text-[10px] uppercase font-semibold tracking-wider text-slate-500">
              <tr>
                <th class="px-4 py-3 text-left">Produit</th>
                <th class="px-4 py-3 text-left">Boutique / Catégorie</th>
                <th class="px-4 py-3 text-right">Prix</th>
                <th class="px-4 py-3 text-center">Stock</th>
                <th class="px-4 py-3 text-center">Statut</th>
                <th class="px-4 py-3 text-center">Action</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-100 text-slate-600">
              <tr *ngFor="let p of filteredProducts()" class="hover:bg-slate-50 transition">
                <td class="px-4 py-3">
                  <div class="font-semibold text-slate-900">{{ p.name }}</div>
                  <div class="text-xs text-slate-400 mt-0.5">#{{ p.id.slice(0, 6) }}</div>
                </td>
                <td class="px-4 py-3">
                  <div class="text-xs text-slate-700 truncate max-w-[160px]">{{ storeName(p.storeId) }}</div>
                  <div class="text-[11px] text-slate-400 truncate max-w-[160px]">{{ p.category?.name || '—' }}</div>
                </td>
                <td class="px-4 py-3 text-right font-semibold text-slate-900">{{ formatXAF(p.basePrice, p.currency) }}</td>
                <td class="px-4 py-3 text-center">
                  <span class="px-2 py-1 rounded-full text-[10px] font-bold border"
                        [class]="stockBadgeClass(p)">
                    {{ stockText(p) }}
                  </span>
                </td>
                <td class="px-4 py-3 text-center">
                  <span [class]="'badge badge-' + (p.status || 'active').toLowerCase()">
                    {{ p.status || 'ACTIVE' }}
                  </span>
                </td>
                <td class="px-4 py-3 text-center">
                  <button mat-icon-button class="w-6 h-6 p-1 text-slate-400 hover:text-rose-600" (click)="archive(p)">
                    <mat-icon class="text-[12px]">archive</mat-icon>
                  </button>
                </td>
              </tr>
              <tr *ngIf="filteredProducts().length === 0" class="text-center py-8">
                <td class="text-slate-400 text-xs">Aucun produit correspondant aux filtres.</td>
              </tr>
            </tbody>
          </table>
        </div>

        <div *ngIf="loading" class="flex justify-center py-4">
          <mat-spinner diameter="32"></mat-spinner>
        </div>

        <app-empty-state *ngIf="!loading && !products().length" icon="inventory_2" title="Aucun produit"
                         description="Cliquez sur « Publier un produit » pour ajouter votre premier article en vente."
                         actionLabel="Créer un produit" [actionLink]="['/seller']"></app-empty-state>
      </div>
    </div>
  `
})
export class SellerProductsSection implements OnInit {
  private catalogService = inject(CatalogService);
  private storeService = inject(StoreService);
  private snackbar = inject(SnackbarService);

  loading = false;
  submitting = false;
  showCreateForm = false;
  products = signal<ProductDto[]>([]);
  stores = signal<StoreDto[]>([]);
  categories = signal<CategoryTreeDto[]>([]);

  searchQuery = '';
  statusFilter = '';
  formatXAF = formatXAF;

  form: CreateProductRequest = {
    storeId: '',
    categoryId: '',
    name: '',
    description: '',
    basePrice: undefined as unknown as number,
    compareAtPrice: undefined as unknown as number,
    trackInventory: false
  };

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading = true;
    this.catalogService.myProducts().subscribe({
      next: pg => { this.products.set(pg.content || []); this.loading = false; },
      error: e => { this.loading = false; this.snackbar.error(errText(e)); }
    });
    this.storeService.myStores().subscribe({
      next: pg => this.stores.set((pg.content || []).filter(s => s.status === 'ACTIVE' || s.status === 'PENDING')),
      error: () => {}
    });
    this.catalogService.categoryTree().subscribe({
      next: t => this.categories.set(t || []),
      error: () => {}
    });
  }

  openCreateForm(): void {
    this.showCreateForm = true;
    this.form = {
      storeId: '',
      categoryId: '',
      name: '',
      description: '',
      basePrice: undefined as unknown as number,
      compareAtPrice: undefined as unknown as number,
      trackInventory: false
    };
  }

  closeCreateForm(): void {
    this.showCreateForm = false;
  }

  validForm(): boolean {
    return !!this.form.storeId && !!this.form.categoryId && !!this.form.name.trim()
      && this.form.basePrice !== undefined && this.form.basePrice !== null && this.form.basePrice >= 0;
  }

  create(): void {
    if (!this.validForm()) return;
    this.submitting = true;
    this.catalogService.createProduct({
      ...this.form,
      basePrice: Number(this.form.basePrice),
      compareAtPrice: this.form.compareAtPrice === undefined || this.form.compareAtPrice === null
        ? undefined : Number(this.form.compareAtPrice)
    }).subscribe({
      next: p => {
        this.submitting = false;
        this.showCreateForm = false;
        this.snackbar.success('Produit « ' + p.name + ' » publié avec succès.');
        this.products.update(arr => [p, ...arr]);
      },
      error: e => { this.submitting = false; this.snackbar.error(errText(e, 'Publication impossible.')); }
    });
  }

  archive(p: ProductDto): void {
    if (!confirm('Archiver ce produit ?')) return;
    this.catalogService.archiveProduct(p.id).subscribe({
      next: () => { this.snackbar.success('Produit archivé.'); this.products.update(arr => arr.filter(x => x.id !== p.id)); },
      error: e => this.snackbar.error(errText(e))
    });
  }

  /** Stores the seller may publish into: ACTIVE and PENDING (matches original behavior). */
  formStores(): StoreDto[] {
    return this.stores();
  }

  storeName(storeId: string): string {
    const s = this.stores().find(x => x.id === storeId);
    return s ? s.name : storeId;
  }

  flatCategories(): { id: string; name: string }[] {
    const out: { id: string; name: string }[] = [];
    const walk = (nodes: CategoryTreeDto[]) => nodes.forEach(n => { out.push({ id: n.id, name: n.name }); walk(n.children || []); });
    walk(this.categories());
    return out;
  }

  filteredProducts(): ProductDto[] {
    let res = this.products();
    if (this.searchQuery.trim()) {
      const q = this.searchQuery.trim().toLowerCase();
      res = res.filter(p => p.name.toLowerCase().includes(q));
    }
    if (this.statusFilter) {
      res = res.filter(p => (p.status || '').toUpperCase() === this.statusFilter.toUpperCase());
    }
    return res;
  }

  stockBadgeClass(p: ProductDto): string {
    if (!p.trackInventory) return 'bg-slate-100 text-slate-600 border-slate-200';
    if (p.totalStock !== undefined && p.totalStock !== null) {
      if (p.totalStock <= 0) return 'bg-rose-50 text-rose-600 border-rose-200';
      if (p.totalStock <= 5) return 'bg-amber-50 text-amber-700 border-amber-200';
      return 'bg-emerald-50 text-emerald-600 border-emerald-200';
    }
    return 'bg-slate-100 text-slate-600 border-slate-200';
  }

  stockText(p: ProductDto): string {
    if (!p.trackInventory) return 'Non suivi';
    if (p.totalStock !== undefined && p.totalStock !== null) return p.totalStock.toString();
    return '—';
  }
}
