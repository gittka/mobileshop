import { Component } from '@angular/core';
import { RouterOutlet, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from './shared/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, MatToolbarModule, MatButtonModule, MatIconModule],
  template: `
    <mat-toolbar color="primary" class="flex justify-between items-center shadow-md">
      <span class="text-xl font-bold cursor-pointer" routerLink="/">Marketplace</span>
      <div class="flex items-center space-x-4">
        <a mat-button routerLink="/home">Accueil</a>
        <a mat-button routerLink="/catalog">Produits</a>
        <a mat-button routerLink="/stores">Boutiques</a>

        <ng-container *ngIf="authService.isAuthenticated(); else unauthenticated">
          <a mat-button *ngIf="authService.isSellerOrAdmin()" routerLink="/seller"><mat-icon>storefront</mat-icon> Espace vendeur</a>
          <a mat-button routerLink="/messaging"><mat-icon>chat</mat-icon> Discussions</a>
          <a mat-button routerLink="/notifications"><mat-icon>notifications</mat-icon></a>
          <button mat-button color="warn" (click)="authService.logout()">Déconnexion</button>
        </ng-container>
        <ng-template #unauthenticated>
          <a mat-button routerLink="/auth/login">Connexion</a>
          <a mat-raised-button color="accent" routerLink="/auth/register">Inscription</a>
        </ng-template>
      </div>
    </mat-toolbar>
    <main class="container mx-auto p-4 min-h-screen">
      <router-outlet></router-outlet>
    </main>
  `
})
export class AppComponent {
  constructor(public authService: AuthService) {}
}
