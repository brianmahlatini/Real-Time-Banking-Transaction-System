import { Component, OnInit } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { Account, AuditLog, FraudAlert, LedgerTransaction, UserSummary } from '../../core/models/banking.models';

type AdminTab = 'users' | 'accounts' | 'fraud' | 'audit';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [FormsModule, CurrencyPipe, DatePipe],
  template: `
    <section class="page-block">
      <div class="admin-header">
        <div>
          <h2>Admin Console</h2>
          <p class="muted">Operational controls and risk monitoring.</p>
        </div>
        <div class="segmented">
          <button type="button" [class.active]="tab === 'users'" (click)="tab = 'users'">Users</button>
          <button type="button" [class.active]="tab === 'accounts'" (click)="tab = 'accounts'">Accounts</button>
          <button type="button" [class.active]="tab === 'fraud'" (click)="tab = 'fraud'">Fraud</button>
          <button type="button" [class.active]="tab === 'audit'" (click)="tab = 'audit'">Audit</button>
        </div>
      </div>

      @if (tab === 'users') {
        <div class="table-panel">
          <table>
            <thead>
              <tr><th>Name</th><th>Email</th><th>Role</th><th>Enabled</th></tr>
            </thead>
            <tbody>
              @for (user of users; track user.id) {
                <tr>
                  <td>{{ user.fullName }}</td>
                  <td>{{ user.email }}</td>
                  <td><span class="status-pill">{{ user.role }}</span></td>
                  <td>{{ user.enabled ? 'Yes' : 'No' }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }

      @if (tab === 'accounts') {
        <div class="two-column">
          <form class="table-panel form-stack" (ngSubmit)="createAccount()">
            <div class="panel-heading"><h3>Create Account</h3></div>
            <label>
              Owner email
              <input name="ownerEmail" [(ngModel)]="ownerEmail" required>
            </label>
            <label>
              Opening balance
              <input name="openingBalance" type="number" min="0" step="0.01" [(ngModel)]="openingBalance" required>
            </label>
            @if (accountMessage) {
              <div class="success-banner">{{ accountMessage }}</div>
            }
            @if (accountError) {
              <div class="error-banner">{{ accountError }}</div>
            }
            <button class="primary-button" type="submit">Open account</button>
          </form>

          <div class="table-panel">
            <div class="panel-heading"><h3>Accounts</h3></div>
            <table>
              <thead>
                <tr><th>Number</th><th>Owner</th><th>Balance</th><th>Status</th></tr>
              </thead>
              <tbody>
                @for (account of accounts; track account.id) {
                  <tr>
                    <td>{{ account.accountNumber }}</td>
                    <td>{{ account.ownerEmail }}</td>
                    <td>{{ account.balance | currency:'ZAR':'symbol-narrow' }}</td>
                    <td><span class="status-pill">{{ account.status }}</span></td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        </div>
      }

      @if (tab === 'fraud') {
        <div class="table-panel">
          <table>
            <thead>
              <tr><th>Decision</th><th>Amount</th><th>Reason</th><th>Date</th><th></th></tr>
            </thead>
            <tbody>
              @for (alert of fraudAlerts; track alert.id) {
                <tr>
                  <td><span class="status-pill">{{ alert.decision }}</span></td>
                  <td>{{ alert.amount | currency:'ZAR':'symbol-narrow' }}</td>
                  <td>{{ alert.reason }}</td>
                  <td>{{ alert.createdAt | date:'medium' }}</td>
                  <td><button class="small-button" type="button" (click)="resolve(alert.id)">Resolve</button></td>
                </tr>
              } @empty {
                <tr><td colspan="5" class="empty">No open fraud alerts.</td></tr>
              }
            </tbody>
          </table>
        </div>
      }

      @if (tab === 'audit') {
        <div class="table-panel">
          <table>
            <thead>
              <tr><th>Actor</th><th>Action</th><th>Details</th><th>Date</th></tr>
            </thead>
            <tbody>
              @for (log of auditLogs; track log.id) {
                <tr>
                  <td>{{ log.actorEmail }}</td>
                  <td>{{ log.action }}</td>
                  <td>{{ log.details }}</td>
                  <td>{{ log.createdAt | date:'medium' }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `
})
export class AdminComponent implements OnInit {
  tab: AdminTab = 'users';
  users: UserSummary[] = [];
  accounts: Account[] = [];
  transactions: LedgerTransaction[] = [];
  fraudAlerts: FraudAlert[] = [];
  auditLogs: AuditLog[] = [];
  ownerEmail = '';
  openingBalance = 0;
  accountMessage = '';
  accountError = '';

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.reload();
  }

  createAccount(): void {
    this.accountMessage = '';
    this.accountError = '';
    this.api.post<Account>('/accounts', {
      ownerEmail: this.ownerEmail,
      openingBalance: this.openingBalance
    }).subscribe({
      next: (account) => {
        this.accountMessage = `Opened account ${account.accountNumber}`;
        this.ownerEmail = '';
        this.openingBalance = 0;
        this.loadAccounts();
      },
      error: (err) => this.accountError = err.error?.message ?? 'Could not open account'
    });
  }

  resolve(id: string): void {
    this.api.patch<void>(`/admin/fraud-alerts/${id}/resolve`).subscribe(() => this.loadFraud());
  }

  private reload(): void {
    this.api.get<UserSummary[]>('/admin/users').subscribe((users) => this.users = users);
    this.loadAccounts();
    this.api.get<LedgerTransaction[]>('/admin/transactions').subscribe((txs) => this.transactions = txs);
    this.loadFraud();
    this.api.get<AuditLog[]>('/admin/audit-logs').subscribe((logs) => this.auditLogs = logs);
  }

  private loadAccounts(): void {
    this.api.get<Account[]>('/admin/accounts').subscribe((accounts) => this.accounts = accounts);
  }

  private loadFraud(): void {
    this.api.get<FraudAlert[]>('/admin/fraud-alerts').subscribe((alerts) => this.fraudAlerts = alerts);
  }
}
