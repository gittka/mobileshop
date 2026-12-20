import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { StoreService, StoreDto, CreateStoreRequest } from '../../shared/store.service';
import { SnackbarService } from '../../shared/snackbar.service';
import { errText } from '../../shared/http.util';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';

@Component({
  selector: 'app-seller-stores',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink,
    MatCardModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatFormFieldModule,
    MatInputModule,
    EmptyStateComponent
  ],
  template: `
    <div class="flex flex-wrap gap-6 items-start">
      <!-- Create Store Form (1 col) -->
      <div class="bg-white rounded-xl border border-slate-200 shadow-xs p-5 w-full lg:w-[calc(33.333%-0.5rem)] shrink-0">
        <div class="flex items-center gap-2 mb-4 border-b border-slate-100 pb-3">
          <mat-icon class="text-indigo-600">add_business</mat-icon>
          <h3 class="font-semibold text-slate-800 text-base">Créer une boutique</h3>
        </div>

        <div class="space-y-3">
          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Nom de la boutique *</label>
            <mat-form-field appearance="outline" class="w-full">
              <input matInput [(ngModel)]="form.name" placeholder="Ex: Douala Tech Hub">
            </mat-form-field>
          </div>

          <div>
            <label class="block text-xs font-semibold text-slate-700 mb-1">Description</label>
            <mat-form-field appearance="outline" class="w-full">
              <textarea matInput [(ngModel)]="form.description" rows="2" placeholder="Présentez votre enseigne..."></textarea>
            </mat-form-field>
          </div>

          <div class="flex gap-2">
            <div class="flex-1 min-w-0">
              <label class="block text-xs font-semibold text-slate-700 mb-1">Ville</label>
              <mat-form-field appearance="outline" class="w-full">
                <input matInput [(ngModel)]="form.city" placeholder="Douala">
              </mat-form-field>
            </div>
            <div class="flex-1 min-w-0">
              <label class="block text-xs font-semibold text-slate-700 mb-1">Pays</label>
              <mat-form-field appearance="outline" class="w-full">
                <input matInput [(ngModel)]="form.country" placeholder="Cameroun">
              </mat-form-field>
            </div>
          </div>

          <div class="flex gap-2">
            <div class="flex-1 min-w-0">
              <label class="block text-xs font-semibold text-slate-700 mb-1">Email</label>
              <mat-form-field appearance="outline" class="w-full">
                <input matInput [(ngModel)]="form.email" placeholder="contact@shop.cm">
              </mat-form-field>
            </div>
            <div class="flex-1 min-w-0">
              <label class="block text-xs font-semibold text-slate-700 mb-1">Téléphone</label>
              <mat-form-field appearance="outline" class="w-full">
                <input matInput [(ngModel)]="form.phone" placeholder="+237...">
              </mat-form-field>
            </div>
          </div>

          <button mat-flat-button color="primary" class="w-full mt-2 py-2" [disabled]="!form.name.trim() || submitting" (click)="create()">
            <mat-spinner *ngIf="submitting" diameter="18" class="mr-2 inline-block"></mat-spinner>
            Créer la boutique
          </button>
        </div>
      </div>

      <!-- Store Listing (2 cols) -->
      <div class="w-full lg:w-[calc(66.667%-0.5rem)] space-y-4">
        <div class="bg-white rounded-xl border border-slate-200 shadow-xs p-4 flex items-center justify-between">
          <div>
            <h3 class="font-semibold text-slate-800 text-sm">Vos boutiques enregistrées</h3>
            <p class="text-xs text-slate-500">Chaque boutique peut publier ses propres produits et gérer ses commandes</p>
          </div>
          <span class="bg-slate-100 text-slate-700 text-xs font-bold px-2.5 py-1 rounded-full">
            {{ stores().length }} boutique(s)
          </span>
        </div>

        <div *ngIf="loading" class="flex justify-center py-10">
          <mat-spinner diameter="36"></mat-spinner>
        </div>

        <div class="space-y-3" *ngIf="!loading">
          <div *ngFor="let s of stores()" class="bg-white rounded-xl border border-slate-200 p-4 shadow-xs hover:border-indigo-300 transition">
            <div class="flex items-start justify-between gap-3">
              <div>
                <div class="flex items-center gap-2">
                  <h4 class="font-semibold text-slate-900 text-base">{{ s.name }}</h4>
                  <span [class]="'badge badge-' + (s.status || 'pending').toLowerCase()">
                    {{ s.status || 'EN ATTENTE' }}
                  </span>
                </div>
                <p class="text-xs text-slate-500 mt-1" *ngIf="s.description">{{ s.description }}</p>
                <div class="flex items-center gap-4 text-xs text-slate-500 mt-3">
                  <span *ngIf="s.city || s.country" class="flex items-center gap-1">
                    <mat-icon class="text-sm">location_on</mat-icon> {{ locationText(s) }}
                  </span>
                  <span *ngIf="s.email" class="flex items-center gap-1">
                    <mat-icon class="text-sm">email</mat-icon> {{ s.email }}
                  </span>
                  <span *ngIf="s.phone" class="flex items-center gap-1">
                    <mat-icon class="text-sm">phone</mat-icon> {{ s.phone }}
                  </span>
                </div>
                <div class="text-xs text-rose-600 bg-rose-50 p-2 rounded-lg mt-2 border border-rose-100" *ngIf="s.status === 'REJECTED' && s.rejectionReason">
                  <strong>Motif de refus :</strong> {{ s.rejectionReason }}
                </div>
              </div>

              <div class="flex flex-col items-end gap-2">
                <a *ngIf="s.status === 'ACTIVE'" mat-stroked-button color="primary" class="text-xs" [routerLink]="['/stores', s.id]">
                  <mat-icon class="text-sm mr-1">visibility</mat-icon> Voir public
                </a>
              </div>
            </div>
          </div>

          <app-empty-state *ngIf="!stores().length" icon="storefront" title="Aucune boutique" description="Créez votre première boutique en remplissant le formulaire ci-contre."></app-empty-state>
        </div>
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
    this.loadStores();
  }

  loadStores(): void {
    this.loading = true;
    this.storeService.myStores().subscribe({
      next: pg => { this.stores.set(pg.content || []); this.loading = false; },
      error: e => { this.loading = false; this.snackbar.error(errText(e)); }
    });
  }

  create(): void {
    if (!this.form.name.trim()) return;
    this.submitting = true;
    this.storeService.createStore(this.form).subscribe({
      next: s => {
        this.submitting = false;
        this.form = { name: '', description: '', city: '', country: '', email: '', phone: '' };
        this.snackbar.success('Boutique « ' + s.name + ' » créée avec succès.');
        this.stores.update(arr => [s, ...arr]);
      },
      error: e => { this.submitting = false; this.snackbar.error(errText(e, 'Création impossible.')); }
    });
  }
}
