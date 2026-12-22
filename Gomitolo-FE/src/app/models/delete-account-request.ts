export interface DeleteAccountRequest {

    // ID of the user requesting account deletion
    idUser: number;

    // Password required to confirm account deletion
    password: string;

}