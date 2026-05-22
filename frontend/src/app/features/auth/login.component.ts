import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { Role } from '../../core/models/banking.models';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <main class="auth-page">
      <section class="auth-panel">
        <div class="brand-row">
          <span class="brand-mark">BG</span>
          <div>
            <h1>BankGrade</h1>
            <p>Secure transaction operations</p>
          </div>
        </div>

        <form class="form-stack" (ngSubmit)="submit()">
          <label>
            Email
            <input name="email" type="email" autocomplete="email" [(ngModel)]="email" required>
          </label>
          <label>
            Password
            <input name="password" type="password" autocomplete="current-password" [(ngModel)]="password" required>
          </label>
          <label>
            Sign in as
            <select name="loginAs" [(ngModel)]="loginAs">
              <option value="USER">User</option>
              <option value="ADMIN">Admin</option>
            </select>
          </label>
          @if (error) {
            <div class="error-banner">{{ error }}</div>
          }
          <button class="primary-button" type="submit" [disabled]="loading">
            {{ loading ? 'Signing in' : 'Sign in' }}
          </button>
        </form>

        <a routerLink="/register" class="text-link">Create profile</a>
      </section>
      <aside class="auth-aside">
        <div class="vault-visual">
          <span></span><span></span><span></span><span></span>
        </div>
      </aside>
    </main>
  `
})
export class LoginComponent {
  email = '';
  password = '';
  loginAs: Role = 'USER';
  loading = false;
  error = '';

  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  submit(): void {
    this.loading = true;
    this.error = '';
    this.auth.login({ email: this.email, password: this.password, loginAs: this.loginAs }).subscribe({
      next: (session) => this.router.navigateByUrl(session.role === 'ADMIN' ? '/admin' : '/dashboard'),
      error: (err) => {
        this.error = err.error?.message ?? 'Unable to sign in';
        this.loading = false;
      }
    });
  }
}
