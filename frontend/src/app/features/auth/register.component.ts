import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { Role } from '../../core/models/banking.models';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <main class="auth-page">
      <section class="auth-panel">
        <div class="brand-row">
          <span class="brand-mark">BG</span>
          <div>
            <h1>Create profile</h1>
            <p>Identity-first access</p>
          </div>
        </div>

        <form class="form-stack" (ngSubmit)="submit()">
          <label>
            Full name
            <input name="fullName" [(ngModel)]="fullName" autocomplete="name" required>
          </label>
          <label>
            Email
            <input name="email" type="email" [(ngModel)]="email" autocomplete="email" required>
          </label>
          <label>
            Password
            <input name="password" type="password" [(ngModel)]="password" autocomplete="new-password" required minlength="8">
          </label>
          <label>
            Requested profile
            <select name="requestedRole" [(ngModel)]="requestedRole">
              <option value="USER">User</option>
              <option value="ADMIN">Admin</option>
            </select>
          </label>
          @if (error) {
            <div class="error-banner">{{ error }}</div>
          }
          <button class="primary-button" type="submit" [disabled]="loading">
            {{ loading ? 'Creating' : 'Create profile' }}
          </button>
        </form>

        <a routerLink="/login" class="text-link">Back to sign in</a>
      </section>
      <aside class="auth-aside">
        <div class="vault-visual">
          <span></span><span></span><span></span><span></span>
        </div>
      </aside>
    </main>
  `
})
export class RegisterComponent {
  fullName = '';
  email = '';
  password = '';
  requestedRole: Role = 'USER';
  loading = false;
  error = '';

  constructor(private readonly auth: AuthService, private readonly router: Router) {}

  submit(): void {
    this.loading = true;
    this.error = '';
    this.auth.register({
      fullName: this.fullName,
      email: this.email,
      password: this.password,
      requestedRole: this.requestedRole
    }).subscribe({
      next: (session) => this.router.navigateByUrl(session.role === 'ADMIN' ? '/admin' : '/dashboard'),
      error: (err) => {
        this.error = err.error?.message ?? 'Unable to create profile';
        this.loading = false;
      }
    });
  }
}
