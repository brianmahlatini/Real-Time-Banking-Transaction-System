import { Component, OnInit } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { ApiService } from '../../core/services/api.service';
import { Account } from '../../core/models/banking.models';

@Component({
  selector: 'app-accounts',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  template: `
    <section class="page-block">
      <div>
        <h2>Accounts</h2>
        <p class="muted">Your active banking accounts.</p>
      </div>

      <div class="card-grid">
        @for (account of accounts; track account.id) {
          <article class="account-card">
            <div>
              <span class="eyebrow">Account</span>
              <strong>{{ account.accountNumber }}</strong>
            </div>
            <strong class="balance">{{ account.balance | currency:'ZAR':'symbol-narrow' }}</strong>
            <div class="card-footer">
              <span class="status-pill">{{ account.status }}</span>
              <span>{{ account.createdAt | date:'mediumDate' }}</span>
            </div>
          </article>
        } @empty {
          <div class="empty-panel">No accounts have been opened for this profile.</div>
        }
      </div>
    </section>
  `
})
export class AccountsComponent implements OnInit {
  accounts: Account[] = [];

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.api.get<Account[]>('/accounts/me').subscribe((accounts) => this.accounts = accounts);
  }
}
