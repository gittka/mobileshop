import { Routes } from '@angular/router';
import { CatalogListComponent, ProductDetailComponent } from './catalog.component';

export const catalogRoutes: Routes = [
  { path: '', component: CatalogListComponent },
  { path: ':productId', component: ProductDetailComponent }
];
