export type Role = 'ADMIN' | 'USER';
export interface User {
  id: string;
  name: string;
  email: string;
  role: Role;
  enabled: boolean;
  lastLoginAt: string | null;
  createdAt: string;
  updatedAt: string;
}
export interface Session {
  accessToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: User;
}
export interface LoginInput {
  email: string;
  password: string;
}
export interface RegisterInput extends LoginInput {
  name: string;
}
