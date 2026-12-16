import { Routes } from '@angular/router';
import { StoreListComponent, StoreDetailComponent } from './store.component';

export const storeRoutes: Routes = [
  { path: '', component: StoreListComponent },
  { path: ':storeId', component: StoreDetailComponent }
];
