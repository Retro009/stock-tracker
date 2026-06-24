import { CommonModule, DecimalPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { AuthService } from '../../core/auth.service';
import { Holding, Portfolio, Trade, TradeType } from '../../core/models';
import { PortfolioService } from '../../core/portfolio.service';

@Component({
  selector: 'app-dashboard-page',
  imports: [CommonModule, ReactiveFormsModule, DecimalPipe, DatePipe],
  templateUrl: './dashboard-page.component.html',
  styleUrl: './dashboard-page.component.scss',
})
export class DashboardPageComponent {
  private readonly fb = inject(FormBuilder);
  protected readonly authService = inject(AuthService);
  private readonly portfolioService = inject(PortfolioService);

  protected readonly portfolios = signal<Portfolio[]>([]);
  protected readonly holdings = signal<Holding[]>([]);
  protected readonly trades = signal<Trade[]>([]);
  protected readonly statusMessage = signal<string | null>(null);
  protected readonly errorMessage = signal<string | null>(null);
  protected readonly tradeFilter = signal<string>('');

  protected editingHoldingId: number | null = null;
  protected editingTradeId: number | null = null;

  protected readonly portfolioForm = this.fb.nonNullable.group({
    name: ['', [Validators.required]],
    baseCurrency: ['USD', [Validators.required, Validators.minLength(3), Validators.maxLength(10)]],
  });

  protected readonly holdingForm = this.fb.nonNullable.group({
    symbol: ['', [Validators.required]],
    quantity: [0, [Validators.required, Validators.min(0.0001)]],
    totalCost: [0, [Validators.required, Validators.min(0)]],
  });

  protected readonly tradeForm = this.fb.nonNullable.group({
    symbol: ['', [Validators.required]],
    tradeType: ['BUY' as TradeType, [Validators.required]],
    quantity: [0, [Validators.required, Validators.min(0.0001)]],
    pricePerQty: [0, [Validators.required, Validators.min(0)]],
    tradeDate: [new Date().toISOString().slice(0, 10), [Validators.required]],
    notes: [''],
  });

  constructor() {
    this.loadPortfolios();
  }

  protected get activePortfolio(): Portfolio | null {
    return this.authService.activePortfolio();
  }

  protected selectPortfolio(portfolio: Portfolio) {
    this.authService.setActivePortfolio(portfolio);
    this.statusMessage.set(`Active portfolio switched to ${portfolio.name}.`);
    this.loadPortfolioData();
  }

  protected createPortfolio() {
    if (this.portfolioForm.invalid) {
      this.portfolioForm.markAllAsTouched();
      return;
    }

    this.portfolioService.createPortfolio(this.portfolioForm.getRawValue()).subscribe({
      next: (portfolio) => {
        this.portfolioForm.reset({ name: '', baseCurrency: 'USD' });
        this.portfolios.update((current) => [...current, portfolio]);
        this.selectPortfolio(portfolio);
      },
      error: (error) => this.showError(error.error?.message ?? 'Unable to create portfolio'),
    });
  }

  protected saveHolding() {
    const portfolio = this.activePortfolio;
    if (!portfolio) {
      return;
    }

    if (this.holdingForm.invalid) {
      this.holdingForm.markAllAsTouched();
      return;
    }

    const request = this.holdingForm.getRawValue();
    const action = this.editingHoldingId
      ? this.portfolioService.updateHolding(portfolio.id, this.editingHoldingId, request)
      : this.portfolioService.createHolding(portfolio.id, request);

    action.subscribe({
      next: () => {
        this.resetHoldingForm();
        this.showStatus('Holding saved.');
        this.loadHoldings();
      },
      error: (error) => this.showError(error.error?.message ?? 'Unable to save holding'),
    });
  }

  protected editHolding(holding: Holding) {
    this.editingHoldingId = holding.id;
    this.holdingForm.setValue({
      symbol: holding.symbol,
      quantity: holding.quantity,
      totalCost: holding.totalCost,
    });
  }

  protected deleteHolding(holdingId: number) {
    const portfolio = this.activePortfolio;
    if (!portfolio) {
      return;
    }

    this.portfolioService.deleteHolding(portfolio.id, holdingId).subscribe({
      next: () => {
        this.showStatus('Holding deleted.');
        this.loadHoldings();
      },
      error: (error) => this.showError(error.error?.message ?? 'Unable to delete holding'),
    });
  }

  protected saveTrade() {
    const portfolio = this.activePortfolio;
    if (!portfolio) {
      return;
    }

    if (this.tradeForm.invalid) {
      this.tradeForm.markAllAsTouched();
      return;
    }

    const raw = this.tradeForm.getRawValue();
    const request = {
      ...raw,
      notes: raw.notes || null,
    };
    const action = this.editingTradeId
      ? this.portfolioService.updateTrade(portfolio.id, this.editingTradeId, request)
      : this.portfolioService.createTrade(portfolio.id, request);

    action.subscribe({
      next: () => {
        this.resetTradeForm();
        this.showStatus('Trade saved.');
        this.loadTrades();
      },
      error: (error) => this.showError(error.error?.message ?? 'Unable to save trade'),
    });
  }

  protected editTrade(trade: Trade) {
    this.editingTradeId = trade.id;
    this.tradeForm.setValue({
      symbol: trade.symbol,
      tradeType: trade.tradeType,
      quantity: trade.quantity,
      pricePerQty: trade.pricePerQty,
      tradeDate: trade.tradeDate,
      notes: trade.notes ?? '',
    });
  }

  protected deleteTrade(tradeId: number) {
    const portfolio = this.activePortfolio;
    if (!portfolio) {
      return;
    }

    this.portfolioService.deleteTrade(portfolio.id, tradeId).subscribe({
      next: () => {
        this.showStatus('Trade deleted.');
        this.loadTrades();
      },
      error: (error) => this.showError(error.error?.message ?? 'Unable to delete trade'),
    });
  }

  protected applyTradeDateFilter(date: string) {
    this.tradeFilter.set(date);
    this.loadTrades();
  }

  protected clearTradeDateFilter() {
    this.tradeFilter.set('');
    this.loadTrades();
  }

  protected logout() {
    this.authService.logout();
  }

  protected resetHoldingForm() {
    this.editingHoldingId = null;
    this.holdingForm.reset({ symbol: '', quantity: 0, totalCost: 0 });
  }

  protected resetTradeForm() {
    this.editingTradeId = null;
    this.tradeForm.reset({
      symbol: '',
      tradeType: 'BUY',
      quantity: 0,
      pricePerQty: 0,
      tradeDate: new Date().toISOString().slice(0, 10),
      notes: '',
    });
  }

  private loadPortfolios() {
    this.portfolioService.getPortfolios().subscribe({
      next: (portfolios) => {
        this.portfolios.set(portfolios);
        const active = this.authService.activePortfolio();
        const selected =
          portfolios.find((portfolio) => portfolio.id === active?.id) ?? portfolios[0] ?? null;
        if (selected) {
          this.authService.setActivePortfolio(selected);
          this.loadPortfolioData();
        }
      },
      error: (error) => this.showError(error.error?.message ?? 'Unable to load portfolios'),
    });
  }

  private loadPortfolioData() {
    this.loadHoldings();
    this.loadTrades();
  }

  private loadHoldings() {
    const portfolio = this.activePortfolio;
    if (!portfolio) {
      return;
    }

    this.portfolioService.getHoldings(portfolio.id).subscribe({
      next: (holdings) => this.holdings.set(holdings),
      error: (error) => this.showError(error.error?.message ?? 'Unable to load holdings'),
    });
  }

  private loadTrades() {
    const portfolio = this.activePortfolio;
    if (!portfolio) {
      return;
    }

    const date = this.tradeFilter() || undefined;
    this.portfolioService.getTrades(portfolio.id, date).subscribe({
      next: (trades) => this.trades.set(trades),
      error: (error) => this.showError(error.error?.message ?? 'Unable to load trades'),
    });
  }

  private showStatus(message: string) {
    this.errorMessage.set(null);
    this.statusMessage.set(message);
  }

  private showError(message: string) {
    this.statusMessage.set(null);
    this.errorMessage.set(message);
  }
}
