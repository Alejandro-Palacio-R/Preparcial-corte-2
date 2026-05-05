import { CurrencyPipe, DatePipe, DecimalPipe, KeyValuePipe } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AggregationSummary, FinancialInsights } from '../../core/api.types';
import { AuthService } from '../../core/auth.service';
import { FinanceService } from '../../core/finance.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CurrencyPipe, DatePipe, DecimalPipe, KeyValuePipe, FormsModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  readonly banks = ['Bancolombia', 'Nequi', 'Davivienda', 'Banco de Bogota', 'RappiPay', 'BBVA', 'Banco Popular'];
  readonly summary = signal<AggregationSummary | null>(null);
  readonly insights = signal<FinancialInsights | null>(null);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly showBankModal = signal(false);
  readonly savingBank = signal(false);
  readonly bankError = signal('');
  readonly removingConnectionId = signal<number | null>(null);
  selectedBank = this.banks[0];
  bankKey = '';

  constructor(
    readonly auth: AuthService,
    private readonly finance: FinanceService
  ) {
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');
    this.finance.summary().subscribe({
      next: (summary) => {
        this.summary.set(summary);
        this.finance.insights().subscribe({
          next: (insights) => {
            this.insights.set(insights);
            this.loading.set(false);
          },
          error: () => this.fail()
        });
      },
      error: () => this.fail()
    });
  }

  logout(): void {
    this.auth.logout();
  }

  openBankModal(): void {
    this.bankError.set('');
    this.showBankModal.set(true);
  }

  closeBankModal(): void {
    if (!this.savingBank()) {
      this.showBankModal.set(false);
    }
  }

  addBank(): void {
    const accessKey = this.bankKey.trim();
    if (!/^[A-Za-z0-9]+$/.test(accessKey)) {
      this.bankError.set('La llave solo puede tener letras y numeros.');
      return;
    }

    this.savingBank.set(true);
    this.bankError.set('');
    this.finance.addBank({ institutionName: this.selectedBank, accessKey }).subscribe({
      next: (summary) => {
        this.summary.set(summary);
        this.bankKey = '';
        this.showBankModal.set(false);
        this.refreshInsights(() => this.savingBank.set(false));
      },
      error: (response) => {
        this.bankError.set(response?.error?.message ?? 'No fue posible agregar el banco.');
        this.savingBank.set(false);
      }
    });
  }

  removeBank(connectionId: number): void {
    if (this.removingConnectionId() !== null) {
      return;
    }

    this.removingConnectionId.set(connectionId);
    this.error.set('');
    this.finance.removeBank(connectionId).subscribe({
      next: (summary) => {
        this.summary.set(summary);
        this.refreshInsights(() => this.removingConnectionId.set(null));
      },
      error: () => {
        this.removingConnectionId.set(null);
        this.error.set('No fue posible quitar el banco.');
      }
    });
  }

  private refreshInsights(done: () => void): void {
    this.finance.insights().subscribe({
      next: (insights) => {
        this.insights.set(insights);
        done();
      },
      error: () => {
        done();
        this.fail();
      }
    });
  }

  private fail(): void {
    this.error.set('No fue posible consultar el backend desplegado en AWS.');
    this.loading.set(false);
  }
}
