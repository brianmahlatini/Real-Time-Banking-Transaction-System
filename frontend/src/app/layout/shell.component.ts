import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/services/auth.service';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="app-shell">
      <aside class="sidebar">
        <div class="brand-row compact">
          <span class="brand-mark">BG</span>
          <div>
            <strong>BankGrade</strong>
            <small>{{ auth.session()?.role }}</small>
          </div>
        </div>
        <nav>
          <a routerLink="/dashboard" routerLinkActive="active">Dashboard</a>
          <a routerLink="/accounts" routerLinkActive="active">Accounts</a>
          <a routerLink="/transfers" routerLinkActive="active">Transfer</a>
          <a routerLink="/ledger" routerLinkActive="active">Ledger</a>
          @if (auth.hasRole('ADMIN')) {
            <a routerLink="/admin" routerLinkActive="active">Admin</a>
          }
        </nav>
        <button class="ghost-button" type="button" (click)="auth.logout()">Sign out</button>
      </aside>

      <section class="workspace">
        <header class="topbar">
          <div>
            <span class="eyebrow">Signed in</span>
            <strong>{{ auth.session()?.fullName }}</strong>
          </div>
          <span class="status-pill">{{ auth.session()?.email }}</span>
        </header>
        <router-outlet />
      </section>
    </div>
  `
})
export class ShellComponent {
  constructor(readonly auth: AuthService) {}
}
