export interface User {
    id: number;
    username: string;
    email: string;
    imageUrl: string;
    role: UserRole;
    status: UserStatus;
}

export type UserRole = 'SUPER_MANAGER' | 'BUYER' | 'MANAGER';

export type UserStatus = 'ACTIVE' | 'INACTIVE' | 'SUSPENDED' | 'PASSWORD_CHANGE_REQUIRED';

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
