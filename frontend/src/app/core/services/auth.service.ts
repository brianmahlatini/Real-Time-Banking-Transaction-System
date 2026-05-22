import { Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { ApiService } from './api.service';
import { AuthResponse, Role } from '../models/banking.models';

interface LoginPayload {
  email: string;
  password: string;
  loginAs: Role;
}

interface RegisterPayload {
  fullName: string;
  email: string;
  password: string;
  requestedRole: Role;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly storageKey = 'bankgrade.auth';
  readonly session = signal<AuthResponse | null>(this.readSession());

  constructor(private readonly api: ApiService, private readonly router: Router) {}

  login(payload: LoginPayload): Observable<AuthResponse> {
    return this.api.post<AuthResponse>('/auth/login', payload).pipe(tap((session) => this.setSession(session)));
  }

  register(payload: RegisterPayload): Observable<AuthResponse> {
    return this.api.post<AuthResponse>('/auth/register', payload).pipe(tap((session) => this.setSession(session)));
  }

  logout(): void {
    localStorage.removeItem(this.storageKey);
    this.session.set(null);
    this.router.navigateByUrl('/login');
  }

  token(): string | null {
    return this.session()?.token ?? null;
  }

  hasRole(role: Role): boolean {
    return this.session()?.role === role;
  }

  private setSession(session: AuthResponse): void {
    localStorage.setItem(this.storageKey, JSON.stringify(session));
    this.session.set(session);
  }

  private readSession(): AuthResponse | null {
    const raw = localStorage.getItem(this.storageKey);
    if (!raw) {
      return null;
    }
    try {
      return JSON.parse(raw) as AuthResponse;
    } catch {
      localStorage.removeItem(this.storageKey);
      return null;
    }
  }
}
