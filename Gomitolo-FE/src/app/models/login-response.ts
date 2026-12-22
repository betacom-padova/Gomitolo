import { UserRole } from './user-role';

// Represents the authentication response returned by the backend
export interface LoginResponse {

  idUser: number;
  username: string;
  role: UserRole;
  msg: string;

  // JWT authentication information
  accessToken: string;
  tokenType: string;
  expiresIn: number;

}