import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MessagingService, ConversationDto, MessageDto } from '../shared/messaging.service';
import { StoreService } from '../shared/store.service';
import { SnackbarService } from '../shared/snackbar.service';
import { errText } from '../shared/http.util';
import { EmptyStateComponent } from '../shared/ui/empty-state.component';

@Component({
  selector: 'app-messaging',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, MatCardModule, MatListModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, EmptyStateComponent],
  template: `
    <h1 class="text-2xl font-bold mb-4">Discussions</h1>
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
      <div class="lg:col-span-1 space-y-2">
        <div *ngIf="loading()" class="flex justify-center py-6"><mat-spinner></mat-spinner></div>
        <mat-card *ngFor="let c of conversations()" class="p-3 cursor-pointer hover:bg-indigo-50 transition"
                  [class.bg-indigo-50]="c.id === active()?.id" (click)="open(c)">
          <div class="flex items-center justify-between">
            <div class="font-medium">{{ subject(c) }}</div>
            <span *ngIf="(c.unreadCount || 0) > 0" class="bg-indigo-600 text-white text-xs rounded-full px-2">{{ c.unreadCount }}</span>
          </div>
          <div class="text-xs text-gray-500">{{ c.updatedAt | date:'short' }}</div>
        </mat-card>
        <app-empty-state *ngIf="!loading() && !conversations().length" icon="chat" title="Aucune discussion" description="Contactez une boutique depuis une commande ou une fiche boutique."></app-empty-state>
      </div>

      <div class="lg:col-span-2">
        <mat-card class="flex flex-col h-[600px]" *ngIf="active(); else noThread">
          <mat-card-header class="border-b p-4"><mat-card-title>{{ subject(active()!) }}</mat-card-title></mat-card-header>
          <div class="flex-1 overflow-y-auto p-4 space-y-2">
            <div *ngFor="let m of messages()" class="flex">
              <div class="max-w-[70%] rounded-lg p-2 text-sm" [class.bg-indigo-600]="mine(m)" [class.bg-slate-100]="!mine(m)"
                   [class.self-end]="mine(m)" [class.self-start]="!mine(m)">
                {{ m.content }}
                <div class="text-[10px] opacity-60 mt-1">{{ m.createdAt | date:'short' }}</div>
              </div>
            </div>
          </div>
          <div class="p-3 border-t flex gap-2">
            <input matInput class="flex-1" [(ngModel)]="draft" (keyup.enter)="send()" placeholder="Écrire un message…">
            <button mat-flat-button color="primary" [disabled]="!draft.trim()" (click)="send()">Envoyer</button>
          </div>
        </mat-card>
        <ng-template #noThread><app-empty-state icon="forum" title="Sélectionnez une discussion"></app-empty-state></ng-template>
      </div>
    </div>
  `
})
export class MessagingComponent implements OnInit {
  private messagingService = inject(MessagingService);
  private storeService = inject(StoreService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snackbar = inject(SnackbarService);

  loading = signal(true);
  conversations = signal<ConversationDto[]>([]);
  active = signal<ConversationDto | null>(null);
  messages = signal<MessageDto[]>([]);
  draft = '';
  private storeNames = new Map<string, string>();

  ngOnInit(): void {
    this.load();
    // Support pre-opening a thread started from an order/store page: ?storeId=x[&orderId=y]
    const qp = this.route.snapshot.queryParams;
    if (qp['storeId']) {
      this.messagingService.createConversation(qp['storeId'], qp['subject'] || undefined, qp['orderId'] || undefined).subscribe({
        next: c => { this.conversations.update(arr => [c, ...arr.filter(x => x.id !== c.id)]); this.open(c); },
        error: e => this.snackbarErr(e)
      });
    }
  }

  load(): void {
    this.loading.set(true);
    this.messagingService.myConversations().subscribe({
      next: arr => { this.conversations.set(arr || []); this.loading.set(false); this.cacheStoreNames(); },
      error: e => { this.loading.set(false); this.snackbarErr(e); }
    });
  }

  private cacheStoreNames(): void {
    this.storeService.listStores(undefined, 0, 100).subscribe({
      next: pg => pg.content.forEach(s => this.storeNames.set(s.id, s.name)),
      error: () => {}
    });
  }

  subject(c: ConversationDto): string {
    return c.subject || (c.storeId ? (this.storeNames.get(c.storeId) || 'Discussion boutique') : 'Discussion');
  }

  open(c: ConversationDto): void {
    this.active.set(c);
    this.messages.set([]);
    this.messagingService.messages(c.id).subscribe({ next: arr => this.messages.set(arr || []), error: () => {} });
    this.messagingService.markRead(c.id).subscribe({
      next: () => this.conversations.update(all => all.map(x => x.id === c.id ? { ...x, unreadCount: 0 } : x)),
      error: () => {}
    });
  }

  send(): void {
    const c = this.active(); if (!c || !this.draft.trim()) return;
    const content = this.draft.trim(); this.draft = '';
    this.messagingService.sendMessage(c.id, content).subscribe({
      next: m => { this.messages.update(arr => [...arr, m]); },
      error: e => this.snackbarErr(e)
    });
  }

  mine(m: MessageDto): boolean {
    // Messages from the store are the other side; anything else is "mine".
    return m.senderType !== 'STORE';
  }

  private snackbarErr(e: unknown): void {
    this.snackbar.error(errText(e, 'Erreur lors de la consultation des discussions.'));
  }
}
