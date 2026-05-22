import { Component, OnInit } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { ApiService } from '../../core/services/api.service';
import { Account, LedgerTransaction } from '../../core/models/banking.models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  template: `
    <section class="page-block">
      <div>
        <h2>Dashboard</h2>
        <p class="muted">Balances, movement, and account health.</p>
      </div>

      <div class="metric-grid">
        <article class="metric">
          <span>Total balance</span>
          <strong>{{ totalBalance | currency:'ZAR':'symbol-narrow' }}</strong>
        </article>
        <article class="metric">
          <span>Accounts</span>
          <strong>{{ accounts.length }}</strong>
        </article>
        <article class="metric">
          <span>Recent transfers</span>
          <strong>{{ transactions.length }}</strong>
        </article>
      </div>

      <div class="table-panel">
        <div class="panel-heading">
          <h3>Latest Ledger</h3>
        </div>
        <table>
          <thead>
            <tr>
              <th>Reference</th>
              <th>Amount</th>
              <th>Status</th>
              <th>Date</th>
            </tr>
          </thead>
          <tbody>
            @for (tx of transactions.slice(0, 8); track tx.id) {
              <tr>
                <td>{{ tx.reference }}</td>
                <td>{{ tx.amount | currency:'ZAR':'symbol-narrow' }}</td>
                <td><span class="status-pill">{{ tx.status }}</span></td>
                <td>{{ tx.createdAt | date:'medium' }}</td>
              </tr>
            } @empty {
              <tr><td colspan="4" class="empty">No ledger activity yet.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </section>
  `
})
export class DashboardComponent implements OnInit {
  accounts: Account[] = [];
  transactions: LedgerTransaction[] = [];

  constructor(private readonly api: ApiService) {}

  get totalBalance(): number {
    return this.accounts.reduce((sum, account) => sum + Number(account.balance), 0);
  }

  ngOnInit(): void {
    this.api.get<Account[]>('/accounts/me').subscribe((accounts) => this.accounts = accounts);
    this.api.get<LedgerTransaction[]>('/transactions/me').subscribe((txs) => this.transactions = txs);
  }
}
