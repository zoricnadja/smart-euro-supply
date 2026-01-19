export interface User {
    id: number;
    username: string;
    email: string;
    imageUrl: string;
    role: UserRole;
}

export type UserRole = 'SUPER_MANAGER' | 'BUYER' | 'MANAGER';

export interface LoginRequest {
    username: string;
    password: string;
}

export interface RegistrationRequest {
    username: string;
    password: string;
    email: string;
}

export interface UserTokenState{
  accessToken: string;
  expiresIn: number;
}