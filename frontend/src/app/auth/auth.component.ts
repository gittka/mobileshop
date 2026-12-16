import { Component, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { AuthService } from '../shared/auth.service';
import { SnackbarService } from '../shared/snackbar.service';
import { errText } from '../shared/http.util';

@Component({
  selector: 'app-auth-login',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterLink,
    MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule
  ],
  template: `
    <div class="flex justify-center items-center min-h-[80vh] px-4">
      <mat-card class="w-full max-w-md p-6 shadow-xl rounded-2xl bg-white">
        <mat-card-header class="mb-6 flex flex-col items-center">
          <div class="bg-indigo-100 p-3 rounded-full mb-2">
            <mat-icon class="text-indigo-600">lock</mat-icon>
          </div>
          <mat-card-title class="text-2xl font-bold text-gray-800">Connexion</mat-card-title>
          <p class="text-sm text-gray-500 mt-1">Accédez à votre espace Marketplace</p>
        </mat-card-header>

        <mat-card-content>
          <form [formGroup]="loginForm" (ngSubmit)="onSubmit()" class="flex flex-col space-y-4">
            <mat-form-field appearance="outline" class="w-full">
              <mat-label>Email</mat-label>
              <input matInput type="email" formControlName="email" placeholder="votre@email.com" required>
              <mat-error *ngIf="loginForm.get('email')?.hasError('required')">L'email est requis</mat-error>
              <mat-error *ngIf="loginForm.get('email')?.hasError('email')">Format d'email invalide</mat-error>
            </mat-form-field>

            <mat-form-field appearance="outline" class="w-full">
              <mat-label>Mot de passe</mat-label>
              <input matInput [type]="hidePassword ? 'password' : 'text'" formControlName="password" required>
              <button mat-icon-button matSuffix (click)="hidePassword = !hidePassword" [attr.aria-label]="'Hide password'" type="button">
                <mat-icon>{{hidePassword ? 'visibility_off' : 'visibility'}}</mat-icon>
              </button>
              <mat-error *ngIf="loginForm.get('password')?.hasError('required')">Le mot de passe est requis</mat-error>
            </mat-form-field>

            <div *ngIf="errorMessage()" class="p-3 bg-red-50 border border-red-200 text-red-700 text-sm rounded-lg">
              {{ errorMessage() }}
            </div>

            <button mat-flat-button color="primary" class="w-full py-3 text-lg font-medium rounded-lg" [disabled]="loginForm.invalid || isLoading()">
              <mat-spinner *ngIf="isLoading()" diameter="24" class="inline-block mr-2"></mat-spinner>
              <span *ngIf="!isLoading()">Se connecter</span>
            </button>
          </form>

          <div class="mt-6 text-center text-sm text-gray-600">
            Pas encore de compte ?
            <a routerLink="/auth/register" class="text-indigo-600 font-semibold hover:underline">Créer un compte</a>
          </div>
        </mat-card-content>
      </mat-card>
    </div>
  `
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private snackbar = inject(SnackbarService);

  hidePassword = true;
  isLoading = signal(false);
  errorMessage = signal<string | null>(null);

  loginForm: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]]
  });

  onSubmit() {
    if (this.loginForm.invalid) return;
    this.isLoading.set(true);
    this.errorMessage.set(null);

    const val = this.loginForm.value;
    this.authService.login({ email: val.email, password: val.password }).subscribe({
      next: () => {
        this.isLoading.set(false);
        this.snackbar.success('Connexion réussie !');
        const returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/home';
        this.router.navigateByUrl(returnUrl);
      },
      error: (err) => {
        this.isLoading.set(false);
        const msg = errText(err, 'Échec de la connexion. Vérifiez vos identifiants.');
        this.errorMessage.set(msg);
        this.snackbar.error(msg);
      }
    });
  }
}

@Component({
  selector: 'app-auth-register',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterLink,
    MatCardModule, MatFormFieldModule, MatInputModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule
  ],
  template: `
    <div class="flex justify-center items-center min-h-[85vh] px-4">
      <mat-card class="w-full max-w-lg p-6 shadow-xl rounded-2xl bg-white">
        <mat-card-header class="mb-6 flex flex-col items-center">
          <div class="bg-emerald-100 p-3 rounded-full mb-2">
            <mat-icon class="text-emerald-600">person_add</mat-icon>
          </div>
          <mat-card-title class="text-2xl font-bold text-gray-800">Inscription</mat-card-title>
          <p class="text-sm text-gray-500 mt-1">Rejoignez la Marketplace multi-boutiques</p>
        </mat-card-header>

        <mat-card-content>
          <form [formGroup]="registerForm" (ngSubmit)="onSubmit()" class="flex flex-col space-y-4">
            <mat-form-field appearance="outline" class="w-full">
              <mat-label>Email</mat-label>
              <input matInput type="email" formControlName="email" placeholder="votre@email.com" required>
              <mat-error *ngIf="registerForm.get('email')?.hasError('required')">L'email est requis</mat-error>
              <mat-error *ngIf="registerForm.get('email')?.hasError('email')">Format d'email invalide</mat-error>
            </mat-form-field>

            <div class="flex flex-col sm:flex-row gap-4">
              <mat-form-field appearance="outline" class="w-full sm:w-1/2">
                <mat-label>Prénom</mat-label>
                <input matInput formControlName="firstName" required>
                <mat-error *ngIf="registerForm.get('firstName')?.hasError('required')">Prénom requis</mat-error>
              </mat-form-field>
              <mat-form-field appearance="outline" class="w-full sm:w-1/2">
                <mat-label>Nom</mat-label>
                <input matInput formControlName="lastName" required>
                <mat-error *ngIf="registerForm.get('lastName')?.hasError('required')">Nom requis</mat-error>
              </mat-form-field>
            </div>

            <mat-form-field appearance="outline" class="w-full">
              <mat-label>Téléphone (optionnel)</mat-label>
              <input matInput formControlName="phone" placeholder="+237...">
            </mat-form-field>

            <mat-form-field appearance="outline" class="w-full">
              <mat-label>Mot de passe</mat-label>
              <input matInput [type]="hidePassword ? 'password' : 'text'" formControlName="password" required>
              <button mat-icon-button matSuffix (click)="hidePassword = !hidePassword" type="button">
                <mat-icon>{{hidePassword ? 'visibility_off' : 'visibility'}}</mat-icon>
              </button>
              <mat-error *ngIf="registerForm.get('password')?.hasError('required')">Le mot de passe est requis</mat-error>
              <mat-error *ngIf="registerForm.get('password')?.hasError('minlength')">Minimum 6 caractères</mat-error>
            </mat-form-field>

            <div *ngIf="errorMessage()" class="p-3 bg-red-50 border border-red-200 text-red-700 text-sm rounded-lg">
              {{ errorMessage() }}
            </div>

            <button mat-flat-button color="accent" class="w-full py-3 text-lg font-medium rounded-lg" [disabled]="registerForm.invalid || isLoading()">
              <mat-spinner *ngIf="isLoading()" diameter="24" class="inline-block mr-2"></mat-spinner>
              <span *ngIf="!isLoading()">S'inscrire</span>
            </button>
          </form>

          <div class="mt-6 text-center text-sm text-gray-600">
            Déjà un compte ?
            <a routerLink="/auth/login" class="text-indigo-600 font-semibold hover:underline">Se connecter</a>
          </div>
        </mat-card-content>
      </mat-card>
    </div>
  `
})
export class RegisterComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);
  private snackbar = inject(SnackbarService);

  hidePassword = true;
  isLoading = signal(false);
  errorMessage = signal<string | null>(null);

  registerForm: FormGroup = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    firstName: ['', [Validators.required]],
    lastName: ['', [Validators.required]],
    phone: [''],
    password: ['', [Validators.required, Validators.minLength(6)]]
  });

  onSubmit() {
    if (this.registerForm.invalid) return;
    this.isLoading.set(true);
    this.errorMessage.set(null);

    const val = this.registerForm.value;
    this.authService.register({
      email: val.email,
      password: val.password,
      firstName: val.firstName,
      lastName: val.lastName,
      phone: val.phone || undefined
    }).subscribe({
      next: () => {
        this.isLoading.set(false);
        this.snackbar.success('Compte créé avec succès ! Veuillez vous connecter.');
        this.router.navigate(['/auth/login']);
      },
      error: (err) => {
        this.isLoading.set(false);
        const msg = errText(err, 'Échec de l\'inscription. Veuillez réessayer.');
        this.errorMessage.set(msg);
        this.snackbar.error(msg);
      }
    });
  }
}
