import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AddBankRequest, AggregationSummary, FinancialInsights } from './api.types';
import { API_URL } from './api.config';

@Injectable({ providedIn: 'root' })
export class FinanceService {
  constructor(private readonly http: HttpClient) {
  }

  summary(): Observable<AggregationSummary> {
    return this.http.get<AggregationSummary>(`${API_URL}/aggregation/summary`);
  }

  insights(): Observable<FinancialInsights> {
    return this.http.get<FinancialInsights>(`${API_URL}/insights`);
  }

  addBank(request: AddBankRequest): Observable<AggregationSummary> {
    return this.http.post<AggregationSummary>(`${API_URL}/aggregation/connections`, request);
  }

  removeBank(connectionId: number): Observable<AggregationSummary> {
    return this.http.delete<AggregationSummary>(`${API_URL}/aggregation/connections/${connectionId}`);
  }
}
