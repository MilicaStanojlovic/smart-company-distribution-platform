export interface LoginRequest { email: string; password: string; }
export interface AuthResponse { jwt: string; }

export interface RegisterRequest {
  email: string;
  password: string;
  profileImage: File;
}

export interface AppUser {
  id: number;
  email: string;
  role: string;
  passwordChanged: boolean;
}
