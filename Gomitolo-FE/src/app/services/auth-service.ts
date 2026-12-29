import { Injectable, inject, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { environment } from '../../environments/environment';
import { RegisterRequest } from '../models/register-request';
import { LoginRequest } from '../models/login-request';
import { LoginResponse } from '../models/login-response';
import { Response } from '../models/response';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  // Inject the HTTP client
  private readonly http = inject(HttpClient);

  // Base URL for authentication-related API endpoints
  private readonly apiUrl = `${environment.apiUrl}/user`;

  // AUTHENTICATION STATE

  // Store the currently authenticated user
  private readonly currentUserSignal = signal<LoginResponse | null>(null);

  // Expose the authentication state as a read-only signal
  readonly currentUser = this.currentUserSignal.asReadonly();

  // Check whether a user is logged in
  readonly isLogged = computed(() => this.currentUser() !== null);

  // Check whether the authenticated user is an administrator
  readonly isAdmin = computed(() => this.currentUser()?.role === 'ADMIN');

  // Check whether the authenticated user is a customer
  readonly isCustomer = computed(() => this.currentUser()?.role === 'CUSTOMER');

  // AUTHENTICATION METHODS

  // Register a new customer
  register(request: RegisterRequest): Observable<Response> {
    return this.http.post<Response>(`${this.apiUrl}/create`, request);
  }

  // Authenticate a user and update the authentication state
  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/login`, request, {withCredentials: true}).pipe(
      tap((response) => {
        this.currentUserSignal.set(response);
      }),
    );
  }

  // Clear the current authentication state
  logout(): void {
    this.currentUserSignal.set(null);
  }

  // Update the username stored in the authentication state
  updateUsername(username: string): void {
    this.currentUserSignal.update((user) => {
      if (!user) {
        return null;
      }

      return {
        ...user,
        username: username,
      };
    });
  }
}
