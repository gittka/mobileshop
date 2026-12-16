import { Routes } from '@angular/router';
import { NotificationsComponent } from './notifications.component';
import { AuthGuard } from '../shared/auth.guard';

export const notificationsRoutes: Routes = [
  { path: '', component: NotificationsComponent, canActivate: [AuthGuard] }
];