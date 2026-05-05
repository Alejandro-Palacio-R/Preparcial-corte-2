export interface AuthResponse {
  token: string;
  fullName: string;
  email: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest extends LoginRequest {
  fullName: string;
}

export interface ConnectionView {
  id: number;
  institutionName: string;
  country: string;
  status: string;
  lastSyncedAt: string;
}

export interface AddBankRequest {
  institutionName: string;
  accessKey: string;
}

export interface AccountView {
  id: number;
  connectionId: number;
  institution: string;
  name: string;
  type: string;
  currency: string;
  balance: number;
}

export interface TransactionView {
  id: number;
  institutionName: string;
  accountName: string;
  description: string;
  category: string;
  amount: number;
  occurredAt: string;
}

export interface AggregationSummary {
  totalBalance: number;
  monthlyIncome: number;
  monthlyExpenses: number;
  connections: ConnectionView[];
  accounts: AccountView[];
  latestTransactions: TransactionView[];
}

export interface FinancialInsights {
  availableCash: number;
  savingsRate: number;
  riskLevel: string;
  recommendations: string[];
  spendingByCategory: Record<string, number>;
}
