export interface UserSummary {
  id: number;
  fullName: string;
  email: string;
}

export interface Portfolio {
  id: number;
  name: string;
  baseCurrency: string;
}

export interface AuthResponse {
  token: string;
  user: UserSummary;
  defaultPortfolio: Portfolio;
}

export interface Holding {
  id: number;
  symbol: string;
  quantity: number;
  totalCost: number;
  averageCostPerQty: number;
  updatedAt: string;
}

export type TradeType = 'BUY' | 'SELL';

export interface Trade {
  id: number;
  symbol: string;
  tradeType: TradeType;
  quantity: number;
  pricePerQty: number;
  totalAmount: number;
  tradeDate: string;
  notes: string | null;
  createdAt: string;
}
