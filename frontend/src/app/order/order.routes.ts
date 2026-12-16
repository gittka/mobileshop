import { Routes } from '@angular/router';
import { OrderListComponent, OrderDetailComponent } from './order.component';
import { AuthGuard } from '../shared/auth.guard';

export const orderRoutes: Routes = [
  { path: '', component: OrderListComponent, canActivate: [AuthGuard] },
  { path: ':orderId', component: OrderDetailComponent, canActivate: [AuthGuard] }
];