import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormGroup, FormControl, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { StoreService, StoreDto, CreateStoreRequest } from '../shared/store.service';
import { CatalogService, ProductDto, CategoryTreeDto, CreateProductRequest } from '../shared/catalog.service';
import { OrderService, OrderDto } from '../shared/order.service';
import { MessagingService, ConversationDto, MessageDto } from '../shared/messaging.service';
import { SnackbarService } from '../shared/snackbar.service';
import { errText, formatXAF } from '../shared/http.util';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';

/* ============================= Stores ============================= */

@Component({
  selector: 'app-seller-stores',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, MatFormFieldModule, MatInputModule, EmptyStateComponent],
  template: `
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <mat-card class="p-4">
        <div class="font-semibold mb-3">Créer une boutique</div>
        <div class="space-y-2">
          <mat-form-field appearance="outline" class="w-full"><mat-label>Nom</mat-label><input matInput [(ngModel)]="form.name"></mat-form-field>
          <mat-form-field appearance="outline" class="w-full"><mat-label>Description</mat-label><textarea matInput [(ngModel)]="form.description" rows="2"></textarea></mat-form-field>
          <div class="grid grid-cols-2 gap-2">
            <mat-form-field appearance="outline"><mat-label>Ville</mat-label><input matInput [(ngModel)]="form.city"></mat-form-field>
            <mat-form-field appearance="outline"><mat-label>Pays</mat-label><input matInput [(ngModel)]="form.country"></mat-form-field>
          </div>
          <div class="grid grid-cols-2 gap-2">
            <mat-form-field appearance="outline"><mat-label>Email</mat-label><input matInput [(ngModel)]="form.email"></mat-form-field>
            <mat-form-field appearance="outline"><mat-label>Téléphone</mat-label><input matInput [(ngModel)]="form.phone"></mat-form-field>
          </div>
          <button mat-flat-button color="primary" [disabled]="!form.name.trim() || submitting" (click)="create()">
            <mat-spinner *ngIf="submitting" diameter="18" class="mr-2 inline-block"></mat-spinner> Créer
          </button>
        </div>
      </mat-card>

      <div class="space-y-3">
        <mat-card *ngFor="let s of stores()" class="p-4">
          <div class="flex items-center justify-between">
            <div class="font-semibold">{{ s.name }}</div>
            <span [class]="'badge badge-' + (s.status || 'pending').toLowerCase()">{{ s.status || 'EN ATTENTE' }}</span>
          </div>
          <div class="text-sm text-gray-500 mt-1" *ngIf="s.rejectionReason">{{ s.rejectionReason }}</div>
          <div class="text-sm text-gray-500" *ngIf="s.city || s.country">{{ locationText(s) }}</div>
          <a *ngIf="s.status === 'ACTIVE'" mat-stroked-button class="mt-2" [routerLink]="['/stores', s.id]"><mat-icon>visibility</mat-icon> Voir la boutique</a>
        </mat-card>
        <app-empty-state *ngIf="!loading && !stores().length" icon="storefront" title="Aucune boutique" description="Créez votre première boutique pour commencer à vendre."></app-empty-state>
        <mat-spinner *ngIf="loading" class="mx-auto block"></mat-spinner>
      </div>
    </div>
  `
})
export class SellerStoresSection implements OnInit {
  private storeService = inject(StoreService);
  private snackbar = inject(SnackbarService);
  loading = false;
  submitting = false;
  stores = signal<StoreDto[]>([]);
  form: CreateStoreRequest = { name: '', description: '', city: '', country: '', email: '', phone: '' };

  locationText(s: StoreDto): string {
    return [s.city, s.country].filter(x => !!x).join(', ');
  }

  ngOnInit(): void {
    this.storeService.myStores().subscribe({
      next: pg => { this.stores.set(pg.content || []); this.loading = false; },
      error: e => { this.loading = false; this.snackbar.error(errText(e)); }
    });
  }

  create(): void {
    this.submitting = true;
    this.storeService.createStore(this.form).subscribe({
      next: s => {
        this.submitting = false;
        this.form = { name: '', description: '', city: '', country: '', email: '', phone: '' };
        this.snackbar.success('Boutique « ' + s.name + ' » créée — en attente de validation.');
        this.stores.update(arr => [s, ...arr]);
      },
      error: e => { this.submitting = false; this.snackbar.error(errText(e, 'Création impossible.')); }
    });
  }
}

/* ============================= Products ============================= */

@Component({
  selector: 'app-seller-products',
  standalone: true,
  imports: [CommonModule, FormsModule, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, MatFormFieldModule, MatInputModule, MatSelectModule, EmptyStateComponent],
  template: `
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <mat-card class="p-4">
        <div class="font-semibold mb-3">Publier un produit</div>
        <div class="space-y-2">
          <mat-form-field appearance="outline" class="w-full">
            <mat-label>Boutique</mat-label>
            <mat-select [(ngModel)]="form.storeId">
              <mat-option *ngFor="let s of stores()" [value]="s.id">{{ s.name }} ({{ s.status || 'PENDING' }})</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline" class="w-full">
            <mat-label>Catégorie</mat-label>
            <mat-select [(ngModel)]="form.categoryId">
              <mat-option *ngFor="let c of flatCategories()" [value]="c.id">{{ c.name }}</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline" class="w-full"><mat-label>Nom du produit</mat-label><input matInput [(ngModel)]="form.name"></mat-form-field>
          <div class="grid grid-cols-2 gap-2">
            <mat-form-field appearance="outline"><mat-label>Prix (XAF)</mat-label><input matInput type="number" min="0" [(ngModel)]="form.basePrice"></mat-form-field>
            <mat-form-field appearance="outline"><mat-label>Prix barré</mat-label><input matInput type="number" min="0" [(ngModel)]="form.compareAtPrice"></mat-form-field>
          </div>
          <mat-form-field appearance="outline" class="w-full"><mat-label>Description</mat-label><textarea matInput [(ngModel)]="form.description" rows="2"></textarea></mat-form-field>
          <label class="flex items-center gap-2 text-sm"><input type="checkbox" [(ngModel)]="form.trackInventory"> Suivre le stock</label>
          <button mat-flat-button color="primary"
                  [disabled]="!form.storeId || !form.categoryId || !form.name.trim() || form.basePrice === undefined || form.basePrice === null || submitting"
                  (click)="create()">
            <mat-spinner *ngIf="submitting" diameter="18" class="mr-2 inline-block"></mat-spinner> Publier
          </button>
        </div>
      </mat-card>

      <div class="space-y-3">
        <div *ngIf="loading" class="flex justify-center py-6"><mat-spinner></mat-spinner></div>
        <mat-card *ngFor="let p of products()" class="p-4 flex items-center justify-between">
          <div>
            <div class="font-semibold">{{ p.name }}</div>
            <div class="text-sm text-gray-500">{{ p.basePrice.toLocaleString() }} XAF · {{ p.status || 'ACTIVE' }}</div>
          </div>
          <button mat-stroked-button color="warn" *ngIf="p.status !== 'ARCHIVED'" (click)="archive(p)"><mat-icon>archive</mat-icon> Archiver</button>
        </mat-card>
        <app-empty-state *ngIf="!loading && !products().length" icon="inventory_2" title="Aucun produit" description="Publiez votre premier produit."></app-empty-state>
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
  products = signal<ProductDto[]>([]);
  stores = signal<StoreDto[]>([]);
  categories = signal<CategoryTreeDto[]>([]);
  form: CreateProductRequest = { storeId: '', categoryId: '', name: '', description: '', basePrice: undefined as unknown as number, compareAtPrice: undefined as unknown as number, trackInventory: false };

  ngOnInit(): void {
    this.catalogService.myProducts().subscribe({
      next: pg => { this.products.set(pg.content || []); this.loading = false; },
      error: e => { this.loading = false; this.snackbar.error(errText(e)); }
    });
    this.storeService.myStores().subscribe({
      next: pg => this.stores.set((pg.content || []).filter(s => s.status === 'ACTIVE' || s.status === 'PENDING')),
      error: () => {}
    });
    this.catalogService.categoryTree().subscribe({ next: t => this.categories.set(t || []), error: () => {} });
  }

  flatCategories(): { id: string; name: string }[] {
    const out: { id: string; name: string }[] = [];
    const walk = (nodes: CategoryTreeDto[]) => nodes.forEach(n => { out.push({ id: n.id, name: n.name }); walk(n.children || []); });
    walk(this.categories());
    return out;
  }

  create(): void {
    this.submitting = true;
    this.catalogService.createProduct({ ...this.form, basePrice: Number(this.form.basePrice) }).subscribe({
      next: p => {
        this.submitting = false;
        this.form = { storeId: '', categoryId: '', name: '', description: '', basePrice: undefined as unknown as number, compareAtPrice: undefined as unknown as number, trackInventory: false };
        this.snackbar.success('Produit « ' + p.name + ' » publié.');
        this.products.update(arr => [p, ...arr]);
      },
      error: e => { this.submitting = false; this.snackbar.error(errText(e, 'Publication impossible.')); }
    });
  }

  archive(p: ProductDto): void {
    this.catalogService.archiveProduct(p.id).subscribe({
      next: () => { this.snackbar.success('Produit archivé.'); this.products.update(arr => arr.filter(x => x.id !== p.id)); },
      error: e => this.snackbar.error(errText(e))
    });
  }
}

/* ============================= Orders ============================= */

const NEXT: Record<string, string> = { PENDING: 'CONFIRMED', CONFIRMED: 'SHIPPED', SHIPPED: 'DELIVERED' };
const NEXT_LABEL: Record<string, string> = { PENDING: 'Confirmer', CONFIRMED: 'Expédier', SHIPPED: 'Marquer livré' };

@Component({
  selector: 'app-seller-orders',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, EmptyStateComponent],
  template: `
    <div *ngIf="loading" class="flex justify-center py-10"><mat-spinner></mat-spinner></div>
    <div class="space-y-3" *ngIf="!loading">
      <mat-card *ngFor="let o of orders()" class="p-4">
        <div class="flex items-center justify-between flex-wrap gap-2">
          <div>
            <div class="font-semibold">Commande #{{ o.id.slice(0,8) }} — {{ o.items.length }} article(s)</div>
            <div class="text-sm text-gray-500">{{ o.createdAt | date:'medium' }}</div>
          </div>
          <div class="text-right">
            <span [class]="'badge badge-' + o.status.toLowerCase()">{{ o.status }}</span>
            <div class="font-bold text-indigo-700">{{ formatXAF(o.totalAmount, o.currency) }}</div>
          </div>
        </div>
        <div *ngFor="let i of o.items" class="text-sm text-gray-600">{{ i.productName }} × {{ i.quantity }}</div>
        <button mat-flat-button *ngIf="NEXT[o.status]" [color]="o.status === 'PENDING' ? 'primary' : 'basic'"
                [disabled]="busy === o.id" (click)="advance(o)">
          <mat-spinner *ngIf="busy === o.id" diameter="16" class="mr-1 inline-block"></mat-spinner> {{ NEXT_LABEL[o.status] }}
        </button>
      </mat-card>
      <app-empty-state *ngIf="!orders().length" icon="receipt_long" title="Aucune commande" description="Les commandes clients de vos boutiques apparaîtront ici."></app-empty-state>
    </div>
  `
})
export class SellerOrdersSection implements OnInit {
  private orderService = inject(OrderService);
  private snackbar = inject(SnackbarService);
  loading = false;
  busy?: string;
  orders = signal<OrderDto[]>([]);
  formatXAF = formatXAF;
  NEXT = NEXT;
  NEXT_LABEL = NEXT_LABEL;

  ngOnInit(): void {
    this.orderService.sellerOrders().subscribe({
      next: arr => { this.orders.set(arr || []); this.loading = false; },
      error: e => { this.loading = false; this.snackbar.error(errText(e)); }
    });
  }

  advance(o: OrderDto): void {
    const target = NEXT[o.status]; if (!target) return;
    this.busy = o.id;
    this.orderService.updateSellerOrderStatus(o.id, target).subscribe({
      next: up => { this.busy = undefined; this.orders.update(all => all.map(x => x.id === up.id ? up : x)); this.snackbar.success('Commande ' + target.toLowerCase() + ' : ' + target); },
      error: e => { this.busy = undefined; this.snackbar.error(errText(e, 'Mise à jour impossible.')); }
    });
  }
}

/* ============================= Messages ============================= */

@Component({
  selector: 'app-seller-messages',
  standalone: true,
  imports: [CommonModule, FormsModule, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, EmptyStateComponent],
  template: `
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <div class="space-y-2">
        <div *ngIf="loading" class="flex justify-center py-6"><mat-spinner></mat-spinner></div>
        <mat-card *ngFor="let c of conversations()" class="p-3 cursor-pointer hover:bg-indigo-50 transition"
                  [class.bg-indigo-50]="active()?.id === c.id" (click)="open(c)">
          <div class="flex items-center justify-between">
            <div class="font-medium">{{ c.subject || 'Client' }}</div>
            <span *ngIf="(c.unreadCount || 0) > 0" class="bg-indigo-600 text-white text-xs rounded-full px-2">{{ c.unreadCount }}</span>
          </div>
          <div class="text-xs text-gray-500">{{ c.updatedAt | date:'short' }}</div>
        </mat-card>
        <app-empty-state *ngIf="!loading && !conversations().length" icon="chat" title="Aucune discussion" description="Les messages clients arrivent ici."></app-empty-state>
      </div>

      <mat-card class="flex flex-col h-[480px]" *ngIf="active(); else noThread">
        <mat-card-header class="border-b p-3"><mat-card-title class="text-sm">{{ active()!.subject || 'Discussion client' }}</mat-card-title></mat-card-header>
        <div class="flex-1 overflow-y-auto p-3 space-y-2">
          <div *ngFor="let m of messages()" class="flex">
            <div class="max-w-[70%] rounded-lg p-2 text-sm" [class.bg-slate-100]="m.senderType !== 'STORE'" [class.bg-indigo-600]="m.senderType === 'STORE'" [class.text-white]="m.senderType === 'STORE'">
              {{ m.content }}
              <div class="text-[10px] opacity-60 mt-1">{{ m.createdAt | date:'short' }}</div>
            </div>
          </div>
        </div>
        <div class="p-3 border-t flex gap-2">
          <input matInput class="flex-1" [(ngModel)]="draft" (keyup.enter)="reply()" placeholder="Répondre…">
          <button mat-flat-button color="primary" [disabled]="!draft.trim()" (click)="reply()">Répondre</button>
        </div>
      </mat-card>
      <ng-template #noThread><app-empty-state icon="forum" title="Sélectionnez une discussion"></app-empty-state></ng-template>
    </div>
  `
})
export class SellerMessagesSection implements OnInit {
  private messagingService = inject(MessagingService);
  private snackbar = inject(SnackbarService);
  loading = false;
  conversations = signal<ConversationDto[]>([]);
  active = signal<ConversationDto | null>(null);
  messages = signal<MessageDto[]>([]);
  draft = '';

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading = true;
    this.messagingService.sellerConversations().subscribe({
      next: arr => { this.conversations.set(arr || []); this.loading = false; },
      error: e => { this.loading = false; this.snackbar.error(errText(e)); }
    });
  }

  open(c: ConversationDto): void {
    this.active.set(c);
    this.messages.set([]);
    this.messagingService.sellerMessages(c.id).subscribe({ next: arr => this.messages.set(arr || []), error: () => {} });
    this.messagingService.sellerMarkRead(c.id).subscribe({
      next: () => this.conversations.update(all => all.map(x => x.id === c.id ? { ...x, unreadCount: 0 } : x)),
      error: () => {}
    });
  }

  reply(): void {
    const c = this.active(); if (!c || !this.draft.trim()) return;
    const content = this.draft.trim(); this.draft = '';
    this.messagingService.sellerReply(c.id, content).subscribe({
      next: m => this.messages.update(arr => [...arr, m]),
      error: e => this.snackbar.error(errText(e, 'Message non envoyé.'))
    });
  }
}

/* ============================= Shell (placed last — references the sections above) ============================= */

@Component({
  selector: 'app-seller-workspace',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, MatCardModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, MatFormFieldModule, MatInputModule, MatSelectModule,
    SellerStoresSection, SellerProductsSection, SellerOrdersSection, SellerMessagesSection],
  template: `
    <h1 class="text-2xl font-bold">Espace vendeur</h1>
    <div class="flex gap-2 mt-4 mb-6 overflow-x-auto">
      <button *ngFor="let t of tabs" mat-flat-button [class]="tab === t.id ? 'text-white' : 'bg-slate-100'"
              [color]="tab === t.id ? 'primary' : 'basic'" (click)="tab = t.id">
        <mat-icon>{{ t.icon }}</mat-icon> {{ t.label }}
      </button>
    </div>
    <ng-container [ngSwitch]="tab">
      <app-seller-stores *ngSwitchCase="'stores'"></app-seller-stores>
      <app-seller-products *ngSwitchCase="'products'"></app-seller-products>
      <app-seller-orders *ngSwitchCase="'orders'"></app-seller-orders>
      <app-seller-messages *ngSwitchCase="'messages'"></app-seller-messages>
    </ng-container>
  `
})
export class SellerWorkspaceComponent {
  tabs = [
    { id: 'stores', label: 'Mes boutiques', icon: 'storefront' },
    { id: 'products', label: 'Mes produits', icon: 'inventory_2' },
    { id: 'orders', label: 'Commandes', icon: 'receipt_long' },
    { id: 'messages', label: 'Messages', icon: 'chat' }
  ];
  tab = 'stores';
}
