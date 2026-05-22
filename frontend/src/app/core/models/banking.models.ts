export type Role = 'ADMIN' | 'USER';
export type AccountStatus = 'ACTIVE' | 'FROZEN' | 'CLOSED';
export type TransactionStatus = 'POSTED' | 'REJECTED' | 'REVIEW_REQUIRED';
export type FraudDecision = 'APPROVED' | 'REVIEW' | 'BLOCKED';

export interface AuthResponse {
  token: string;
  userId: string;
  fullName: string;
  email: string;
  role: Role;
}

export interface Account {
  id: string;
  accountNumber: string;
  ownerEmail: string;
  balance: number;
  status: AccountStatus;
  createdAt: string;
}

export interface LedgerTransaction {
  id: string;
  sourceAccountNumber: string;
  destinationAccountNumber: string;
  amount: number;
  currency: string;
  reference: string;
  status: TransactionStatus;
  createdAt: string;
}

export interface FraudAlert {
  id: string;
  sourceAccountId: string;
  amount: number;
  decision: FraudDecision;
  reason: string;
  resolved: boolean;
  createdAt: string;
}

export interface UserSummary {
  id: string;
  fullName: string;
  email: string;
  role: Role;
  enabled: boolean;
  createdAt: string;
}

export interface AuditLog {
  id: string;
  actorEmail: string;
  action: string;
  details: string;
  createdAt: string;
}
