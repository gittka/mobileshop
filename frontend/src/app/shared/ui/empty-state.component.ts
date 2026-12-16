import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

/** Elegant empty state with icon, title, description and optional CTA link. */
@Component({
  selector: 'app-empty-state',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule, MatButtonModule],
  template: `
    <div class="flex flex-col items-center justify-center py-14 px-6 text-center">
      <div class="bg-slate-100 text-slate-400 p-4 rounded-full mb-4">
        <mat-icon class="text-4xl">{{ icon }}</mat-icon>
      </div>
      <h3 class="text-lg font-semibold text-gray-700">{{ title }}</h3>
      <p *ngIf="description" class="text-sm text-gray-500 mt-1 max-w-md">{{ description }}</p>
      <a *ngIf="actionLabel && actionLink"
         mat-stroked-button color="primary" [routerLink]="actionLink" class="mt-5">
        {{ actionLabel }}
      </a>
    </div>
  `
})
export class EmptyStateComponent {
  @Input() icon = 'search_off';
  @Input() title = 'Rien à afficher';
  @Input() description = '';
  @Input() actionLabel = '';
  @Input() actionLink: string[] | null = null;
}
