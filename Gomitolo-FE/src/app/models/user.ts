import { UserRole } from './user-role';

// Represents user information returned by the backend
export interface User {

  idUser: number;
  username: string;
  email: string;
  phoneNumber: string | null;
  role: UserRole;

}