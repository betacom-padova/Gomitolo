// Represents the data required to register a new user
export interface RegisterRequest {

  username: string;
  email: string;
  password: string;
  phoneNumber?: string;

}