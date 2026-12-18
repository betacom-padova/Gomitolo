// Represents the data required to change the current user's password
export interface ChangePasswordRequest {

  currentPassword: string;
  newPassword: string;

}