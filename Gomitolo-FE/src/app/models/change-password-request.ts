export interface ChangePasswordRequest {

    // ID of the user requesting the password change
    idUser: number;

    // Current password
    currentPassword: string;

    // New password
    newPassword: string;

}