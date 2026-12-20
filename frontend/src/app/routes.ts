import { Routes } from '@angular/router';
import { AuthGuard, RoleGuard } from './shared/auth.guard';
import { HomeComponent } from './home/home.component';
import { CartComponent } from './cart/cart.component';
import { CheckoutComponent } from './checkout/checkout.component';
import { OrderListComponent } from './order/order.component';
import { OrderDetailComponent } from './order/order.component';
import { ReviewSectionComponent } from './review/review.component';
import { MessagingComponent } from './messaging/messaging.component';
import { NotificationsComponent } from './notifications/notifications.component';
import { SellerWorkspaceComponent } from './seller/seller-workspace.component';

export const routes: Routes = [
  { path: 'home', component: HomeComponent },
  { path: 'auth', loadChildren: () => import('./auth/auth.routes').then(m => m.authRoutes) },
  { path: 'catalog', loadChildren: () => import('./catalog/catalog.routes').then(m => m.catalogRoutes) },
  { path: 'stores', loadChildren: () => import('./store/store.routes').then(m => m.storeRoutes) },
  { path: 'store/:storeId', loadChildren: () => import('./store/store.routes').then(m => m.storeRoutes) },
  { path: 'product/:productId', loadChildren: () => import('./catalog/catalog.routes').then(m => m.catalogRoutes) },
  { path: 'cart', component: CartComponent },
  { path: 'checkout', component: CheckoutComponent },
  { path: 'orders', component: OrderListComponent },
  { path: 'orders/:orderId', component: OrderDetailComponent },
  { path: 'review', component: ReviewSectionComponent },
  { path: 'review/:reviewId', component: ReviewSectionComponent },
  { path: 'messaging', component: MessagingComponent },
  { path: 'notifications', component: NotificationsComponent },
  { path: 'seller', component: SellerWorkspaceComponent, canActivate: [RoleGuard(['SELLER'])] },
  { path: '', redirectTo: '/home', pathMatch: 'full' },
  { path: '**', redirectTo: '/home' }
];
