import { Routes } from '@angular/router';
import { ReviewSectionComponent } from './review.component';

export const reviewRoutes: Routes = [
  { path: '', component: ReviewSectionComponent },
  { path: ':reviewId', component: ReviewSectionComponent }
];
