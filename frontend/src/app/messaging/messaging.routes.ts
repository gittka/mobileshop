import { Routes } from '@angular/router';
import { MessagingComponent } from './messaging.component';
import { AuthGuard } from '../shared/auth.guard';

export const messagingRoutes: Routes = [
  { path: '', component: MessagingComponent, canActivate: [AuthGuard] }
];