export interface AuthUser {
  id: string;
  username: string;
  displayName: string;
  role: 'ADMIN';
}

export interface LoginRequest {
  username: string;
  password: string;
  rememberMe: boolean;
}
