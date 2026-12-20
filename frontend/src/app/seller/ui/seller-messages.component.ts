import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MessagingService, ConversationDto, MessageDto } from '../../shared/messaging.service';
import { SnackbarService } from '../../shared/snackbar.service';
import { errText } from '../../shared/http.util';
import { EmptyStateComponent } from '../../shared/ui/empty-state.component';

@Component({
  selector: 'app-seller-messages',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatFormFieldModule,
    MatInputModule,
    EmptyStateComponent
  ],
  template: `
    <div class="h-full flex flex-col lg:flex-row gap-5">
      <!-- Conversations list -->
      <div class="w-full lg:w-96 flex flex-col h-full">
        <div class="bg-white rounded-xl border border-slate-200 shadow-xs p-4 flex items-center justify-between">
          <div class="flex items-center gap-2">
            <mat-icon class="text-indigo-600">chat</mat-icon>
            <h3 class="font-semibold text-slate-800 text-base">Conversations clients</h3>
          </div>
          <span class="bg-indigo-100 text-indigo-700 text-xs font-bold px-2 py-0.5 rounded-full">
            {{ conversations().length }}
          </span>
        </div>

        <div *ngIf="loading" class="flex justify-center py-6 flex-1">
          <mat-spinner diameter="32"></mat-spinner>
        </div>

        <div class="space-y-2 overflow-y-auto flex-1 pr-1" *ngIf="!loading">
          <button *ngFor="let c of conversations()"
                  class="w-full text-left p-3.5 rounded-xl border border-slate-200 hover:bg-indigo-50 hover:border-indigo-200 transition flex items-center justify-between gap-3"
                  [class.border-indigo-200]="active()?.id === c.id"
                  [class.bg-indigo-50]="active()?.id === c.id"
                  (click)="open(c)">
            <div class="min-w-0 flex-1">
              <div class="flex items-center justify-between mb-1">
                <span class="font-semibold text-slate-800 text-sm">{{ c.subject || 'Client ' + (c.customerId?.slice(0, 6) || '') }}</span>
                <span *ngIf="(c.unreadCount || 0) > 0" class="bg-indigo-600 text-white text-[10px] rounded-full px-1.5 py-0.5">
                  {{ c.unreadCount }}
                </span>
              </div>
              <div class="text-xs text-slate-400 truncate">{{ c.updatedAt | date:'short' }}</div>
            </div>
          </button>
          <app-empty-state *ngIf="!conversations().length" icon="chat" title="Aucune discussion"
                           description="Les messages des clients arriveront ici.">
          </app-empty-state>
        </div>
      </div>

      <!-- Conversation detail -->
      <div class="flex-1 h-full flex flex-col lg:border-l lg:border-slate-200">
        <ng-container *ngIf="active(); else noThread">
          <div class="bg-white rounded-xl border-b border-slate-200 p-4 shadow-xs flex items-center justify-between">
            <div>
              <h4 class="font-semibold text-slate-800 text-base">{{ active()!.subject || 'Discussion client' }}</h4>
              <div class="text-xs text-slate-500">{{ active()!.createdAt | date:'medium' }}</div>
            </div>
            <button mat-stroked-button color="primary" class="text-xs px-3 py-1.5"
                    (click)="markReadActive()">
              Marquer comme lu
            </button>
          </div>

          <div class="flex-1 overflow-y-auto p-4 space-y-3 bg-slate-50/40">
            <div *ngFor="let m of messages()" class="flex" [class.flex-row-reverse]="m.senderType === 'STORE'">
              <div class="max-w-[80%] rounded-xl p-2.5 text-sm leading-relaxed"
                   [class.bg-indigo-600]="m.senderType === 'STORE'" [class.text-white]="m.senderType === 'STORE'"
                   [class.bg-white]="m.senderType !== 'STORE'" [class.text-slate-800]="m.senderType !== 'STORE'"
                   [class.shadow-sm]="true"
                   [class.border]="m.senderType !== 'STORE'" [class.border-slate-200]="m.senderType !== 'STORE'">
                {{ m.content }}
                <div class="text-[10px] opacity-60 mt-1">{{ m.createdAt | date:'short' }}</div>
              </div>
            </div>
          </div>

          <div class="p-4 border-t border-slate-200 bg-white flex gap-2 items-end">
            <mat-form-field appearance="outline" class="flex-1 w-0" style="min-width: 0;">
              <input matInput [(ngModel)]="draft" placeholder="Écrire une réponse…"
                     (keyup.enter)="reply()">
            </mat-form-field>
            <button mat-flat-button color="primary" [disabled]="!draft.trim()" (click)="reply()" class="px-4 py-2.5 text-xs font-medium">
              Envoyer
            </button>
          </div>
        </ng-container>

        <ng-template #noThread>
          <div class="flex flex-col items-center justify-center h-full text-center px-6">
            <mat-icon class="text-slate-300 text-4xl mb-3">forum</mat-icon>
            <h4 class="text-sm font-semibold text-slate-800 mb-1">Sélectionnez une discussion</h4>
            <p class="text-xs text-slate-500">Cliquez sur une conversation à gauche pour échanger avec le client.</p>
          </div>
        </ng-template>
      </div>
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
    this.messagingService.sellerMessages(c.id).subscribe({
      next: arr => this.messages.set(arr || []),
      error: () => {}
    });
    this.messagingService.sellerMarkRead(c.id).subscribe({
      next: () => this.conversations.update(all => all.map(x => x.id === c.id ? { ...x, unreadCount: 0 } : x)),
      error: () => {}
    });
  }

  markReadActive(): void {
    const c = this.active(); if (!c) return;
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
