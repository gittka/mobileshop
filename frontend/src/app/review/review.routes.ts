import { Routes } from '@angular/router';
import { ReviewDetailComponent } from './review.component';

export const reviewRoutes: Routes = [
  { path: '', component: ReviewDetailComponent },
  { path: ':reviewId', component: ReviewDetailComponent }
];
