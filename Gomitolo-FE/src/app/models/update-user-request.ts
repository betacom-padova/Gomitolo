import { UserRole } from './user-role';

// Represents the fields that can be updated for an existing user
export interface UpdateUserRequest {

  idUser: number;
  username?: string;
  email?: string;
  phoneNumber?: string;
  password?: string;
  role?: UserRole;

}