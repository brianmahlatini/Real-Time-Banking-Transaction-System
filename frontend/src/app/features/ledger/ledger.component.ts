import { Component, OnInit } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { ApiService } from '../../core/services/api.service';
import { LedgerTransaction } from '../../core/models/banking.models';

@Component({
  selector: 'app-ledger',
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  template: `
    <section class="page-block">
      <div>
        <h2>Ledger</h2>
        <p class="muted">Posted, rejected, and review-required movement.</p>
      </div>

      <div class="table-panel">
        <table>
          <thead>
            <tr>
              <th>Reference</th>
              <th>From</th>
              <th>To</th>
              <th>Amount</th>
              <th>Status</th>
              <th>Date</th>
            </tr>
          </thead>
          <tbody>
            @for (tx of transactions; track tx.id) {
              <tr>
                <td>{{ tx.reference }}</td>
                <td>{{ tx.sourceAccountNumber }}</td>
                <td>{{ tx.destinationAccountNumber }}</td>
                <td>{{ tx.amount | currency:'ZAR':'symbol-narrow' }}</td>
                <td><span class="status-pill">{{ tx.status }}</span></td>
                <td>{{ tx.createdAt | date:'medium' }}</td>
              </tr>
            } @empty {
              <tr><td colspan="6" class="empty">No transactions yet.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </section>
  `
})
export class LedgerComponent implements OnInit {
  transactions: LedgerTransaction[] = [];

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    this.api.get<LedgerTransaction[]>('/transactions/me').subscribe((txs) => this.transactions = txs);
  }
}
