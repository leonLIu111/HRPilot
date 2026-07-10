import { get, post } from './client';
import type { AuthUser, LoginRequest } from '@/types/auth';

export function getCurrentUser(): Promise<AuthUser> {
  return get<AuthUser>('/auth/me');
}

export function login(request: LoginRequest): Promise<AuthUser> {
  return post<AuthUser, LoginRequest>('/auth/login', request);
}

export function logout(): Promise<void> {
  return post<void>('/auth/logout');
}
