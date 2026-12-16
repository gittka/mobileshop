import { Routes } from '@angular/router';
import { LoginComponent, RegisterComponent } from './auth.component';

export const authRoutes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent }
];
