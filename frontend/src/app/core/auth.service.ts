import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';

import { API_BASE_URL } from './api.config';
import { AuthResponse, Portfolio, UserSummary } from './models';

const TOKEN_KEY = 'stock-tracker-token';
const USER_KEY = 'stock-tracker-user';
const PORTFOLIO_KEY = 'stock-tracker-portfolio';

interface RegisterPayload {
  fullName: string;
  email: string;
  password: string;
}

interface LoginPayload {
  email: string;
  password: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly tokenState = signal<string | null>(localStorage.getItem(TOKEN_KEY));
  private readonly userState = signal<UserSummary | null>(this.readJson<UserSummary>(USER_KEY));
  private readonly activePortfolioState = signal<Portfolio | null>(
    this.readJson<Portfolio>(PORTFOLIO_KEY),
  );

  readonly token = computed(() => this.tokenState());
  readonly user = computed(() => this.userState());
  readonly activePortfolio = computed(() => this.activePortfolioState());
  readonly isAuthenticated = computed(() => !!this.tokenState());

  register(payload: RegisterPayload) {
    return this.http
      .post<AuthResponse>(`${API_BASE_URL}/auth/register`, payload)
      .pipe(tap((response) => this.storeSession(response)));
  }

  login(payload: LoginPayload) {
    return this.http
      .post<AuthResponse>(`${API_BASE_URL}/auth/login`, payload)
      .pipe(tap((response) => this.storeSession(response)));
  }

  logout() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    localStorage.removeItem(PORTFOLIO_KEY);
    this.tokenState.set(null);
    this.userState.set(null);
    this.activePortfolioState.set(null);
    void this.router.navigateByUrl('/login');
  }

  setActivePortfolio(portfolio: Portfolio) {
    localStorage.setItem(PORTFOLIO_KEY, JSON.stringify(portfolio));
    this.activePortfolioState.set(portfolio);
  }

  private storeSession(response: AuthResponse) {
    localStorage.setItem(TOKEN_KEY, response.token);
    localStorage.setItem(USER_KEY, JSON.stringify(response.user));
    localStorage.setItem(PORTFOLIO_KEY, JSON.stringify(response.defaultPortfolio));
    this.tokenState.set(response.token);
    this.userState.set(response.user);
    this.activePortfolioState.set(response.defaultPortfolio);
  }

  private readJson<T>(key: string): T | null {
    const value = localStorage.getItem(key);
    return value ? (JSON.parse(value) as T) : null;
  }
}
