import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { User } from '../models/user';
import { UpdateUserRequest } from '../models/update-user-request';
import { Response } from '../models/response';
import { ChangePasswordRequest } from '../models/change-password-request';
import { DeleteAccountRequest } from '../models/delete-account-request';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  // Inject the HTTP client
  private readonly http = inject(HttpClient);

  // Base URL for user-related API endpoints
  private readonly apiUrl = `${environment.apiUrl}/user`;

  // Retrieve all registered users
  getAllUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/list`);
  }

  // Retrieve a specific user by username
  getByUsername(username: string): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/getByUsername/${encodeURIComponent(username)}`);
  }

  // Search for users by partial username
  searchByUsername(username: string): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/searchByUsername/${encodeURIComponent(username)}`);
  }

  // Update an existing user's information
  updateUser(request: UpdateUserRequest): Observable<Response> {
    return this.http.patch<Response>(`${this.apiUrl}/update`, request);
  }

  // Delete an existing user by ID
  deleteUser(idUser: number): Observable<Response> {
    return this.http.delete<Response>(`${this.apiUrl}/delete/${idUser}`);
  }

  // Change the user's password
  changePassword(request: ChangePasswordRequest): Observable<Response> {
    return this.http.patch<Response>(`${this.apiUrl}/changePassword`, request);
  }

  // Delete the user's account after password verification
  deleteAccount(request: DeleteAccountRequest): Observable<Response> {
    return this.http.post<Response>(`${this.apiUrl}/deleteAccount`, request);
  }
}
