import { Component, OnInit } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { Account, LedgerTransaction } from '../../core/models/banking.models';

@Component({
  selector: 'app-transfer',
  standalone: true,
  imports: [FormsModule, CurrencyPipe],
  template: `
    <section class="page-block two-column">
      <form class="table-panel form-stack" (ngSubmit)="submit()">
        <div class="panel-heading">
          <h2>Transfer Money</h2>
        </div>
        <label>
          From account
          <select name="source" [(ngModel)]="sourceAccountId" required>
            @for (account of accounts; track account.id) {
              <option [value]="account.id">{{ account.accountNumber }} - {{ account.balance | currency:'ZAR':'symbol-narrow' }}</option>
            }
          </select>
        </label>
        <label>
          Destination account id
          <input name="destination" [(ngModel)]="destinationAccountId" required>
        </label>
        <label>
          Amount
          <input name="amount" type="number" min="0.01" step="0.01" [(ngModel)]="amount" required>
        </label>
        <label>
          Reference
          <input name="reference" [(ngModel)]="reference" required>
        </label>
        @if (message) {
          <div class="success-banner">{{ message }}</div>
        }
        @if (error) {
          <div class="error-banner">{{ error }}</div>
        }
        <button class="primary-button" type="submit">Submit transfer</button>
      </form>

      <aside class="table-panel">
        <div class="panel-heading">
          <h3>Available Accounts</h3>
        </div>
        @for (account of accounts; track account.id) {
          <div class="list-row">
            <span>{{ account.accountNumber }}</span>
            <button type="button" class="small-button" (click)="copyDestination(account.id)">Use id</button>
          </div>
        } @empty {
          <p class="empty">No source accounts available.</p>
        }
      </aside>
    </section>
  `
})
export class TransferComponent implements OnInit {
  accounts: Account[] = [];
  sourceAccountId = '';
  destinationAccountId = '';
  amount = 0;
  reference = '';
  message = '';
  error = '';

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.loadAccounts();
  }

  submit(): void {
    this.message = '';
    this.error = '';
    this.api.post<LedgerTransaction>('/transactions/transfer', {
      sourceAccountId: this.sourceAccountId,
      destinationAccountId: this.destinationAccountId,
      amount: this.amount,
      reference: this.reference
    }).subscribe({
      next: (tx) => {
        this.message = `Transfer ${tx.status.toLowerCase().replace('_', ' ')}`;
        this.reference = '';
        this.amount = 0;
        this.loadAccounts();
      },
      error: (err) => this.error = err.error?.message ?? 'Transfer failed'
    });
  }

  copyDestination(id: string): void {
    this.destinationAccountId = id;
  }

  private loadAccounts(): void {
    this.api.get<Account[]>('/accounts/me').subscribe((accounts) => {
      this.accounts = accounts;
      this.sourceAccountId ||= accounts[0]?.id ?? '';
    });
  }
}
