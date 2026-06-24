import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { API_BASE_URL } from './api.config';
import { Holding, Portfolio, Trade, TradeType } from './models';

interface PortfolioPayload {
  name: string;
  baseCurrency: string;
}

interface HoldingPayload {
  symbol: string;
  quantity: number;
  totalCost: number;
}

interface TradePayload {
  symbol: string;
  tradeType: TradeType;
  quantity: number;
  pricePerQty: number;
  tradeDate: string;
  notes: string | null;
}

@Injectable({ providedIn: 'root' })
export class PortfolioService {
  private readonly http = inject(HttpClient);

  getPortfolios() {
    return this.http.get<Portfolio[]>(`${API_BASE_URL}/portfolios`);
  }

  createPortfolio(payload: PortfolioPayload) {
    return this.http.post<Portfolio>(`${API_BASE_URL}/portfolios`, payload);
  }

  getHoldings(portfolioId: number) {
    return this.http.get<Holding[]>(`${API_BASE_URL}/portfolios/${portfolioId}/holdings`);
  }

  createHolding(portfolioId: number, payload: HoldingPayload) {
    return this.http.post<Holding>(`${API_BASE_URL}/portfolios/${portfolioId}/holdings`, payload);
  }

  updateHolding(portfolioId: number, holdingId: number, payload: HoldingPayload) {
    return this.http.put<Holding>(
      `${API_BASE_URL}/portfolios/${portfolioId}/holdings/${holdingId}`,
      payload,
    );
  }

  deleteHolding(portfolioId: number, holdingId: number) {
    return this.http.delete<void>(`${API_BASE_URL}/portfolios/${portfolioId}/holdings/${holdingId}`);
  }

  getTrades(portfolioId: number, date?: string) {
    let params = new HttpParams();
    if (date) {
      params = params.set('date', date);
    }
    return this.http.get<Trade[]>(`${API_BASE_URL}/portfolios/${portfolioId}/trades`, { params });
  }

  createTrade(portfolioId: number, payload: TradePayload) {
    return this.http.post<Trade>(`${API_BASE_URL}/portfolios/${portfolioId}/trades`, payload);
  }

  updateTrade(portfolioId: number, tradeId: number, payload: TradePayload) {
    return this.http.put<Trade>(`${API_BASE_URL}/portfolios/${portfolioId}/trades/${tradeId}`, payload);
  }

  deleteTrade(portfolioId: number, tradeId: number) {
    return this.http.delete<void>(`${API_BASE_URL}/portfolios/${portfolioId}/trades/${tradeId}`);
  }
}
