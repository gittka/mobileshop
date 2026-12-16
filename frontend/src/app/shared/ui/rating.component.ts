import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';

/**
 * Star rating display + optional interactive picker.
 * Read-only by default; set [interactive] to emit (ratingChange) events.
 */
@Component({
  selector: 'app-rating, app-rating-stars',
  standalone: true,
  imports: [CommonModule, MatIconModule],
  template: `
    <div class="rating flex items-center"
         [class.interactive]="interactive"
         [style.font-size.px]="16 * size"
         role="img"
         [attr.aria-label]="'Note : ' + value + ' sur ' + max">
      <ng-container *ngFor="let state of starStates; let i = index">
        <mat-icon
          class="rating-star"
          [class.filled]="state === 'full'"
          [class.half]="state === 'half'"
          [class.empty]="state === 'empty'"
          (click)="pick(i + 1)"
        >{{ state === 'empty' ? 'star_border' : 'star' }}</mat-icon>
      </ng-container>
      <span *ngIf="showValue" class="rating-value text-xs text-gray-500 ml-1">{{ value.toFixed(1) }}</span>
    </div>
  `,
  styles: [`
    .rating-star { width: 1.4em; height: 1.4em; }
    .rating .filled { color: #f59e0b; }
    .rating .half { color: #f59e0b; opacity: 0.55; }
    .rating .empty { color: #cbd5e1; }
    .rating.interactive .rating-star { cursor: pointer; }
  `]
})
export class RatingStars {
  private _value = 0;

  get value(): number { return this._value; }
  @Input() set value(v: number) { this._value = v; }
  @Input() max = 5;
  @Input() size = 1.1;
  @Input() showValue = false;
  @Input() interactive = false;
  @Output() ratingChange = new EventEmitter<number>();

  get starStates(): ('full' | 'half' | 'empty')[] {
    return Array.from({ length: this.max }, (_, i) => {
      const pos = i + 1;
      if (this._value >= pos - 0.26) return 'full';
      if (this._value >= pos - 0.76) return 'half';
      return 'empty';
    });
  }

  pick(n: number): void {
    if (!this.interactive) return;
    this._value = n;
    this.ratingChange.emit(n);
  }
}
