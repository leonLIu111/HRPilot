import { create } from 'zustand';
import { getCurrentUser, login, logout } from '@/api/authApi';
import { ApiError, ApiErrorCode } from '@/api/types';
import type { AuthUser, LoginRequest } from '@/types/auth';

export type AuthStatus = 'idle' | 'loading' | 'authenticated' | 'anonymous' | 'error';

interface AuthState {
  user: AuthUser | null;
  status: AuthStatus;
  hydrate: () => Promise<void>;
  signIn: (request: LoginRequest) => Promise<AuthUser>;
  signOut: () => Promise<void>;
  markAnonymous: () => void;
}

export const useAuthStore = create<AuthState>((set, get) => ({
  user: null,
  status: 'idle',

  hydrate: async () => {
    if (get().status === 'loading' || get().status === 'authenticated') {
      return;
    }
    set({ status: 'loading' });
    try {
      const user = await getCurrentUser();
      set({ user, status: 'authenticated' });
    } catch (error) {
      if (error instanceof ApiError && error.code === ApiErrorCode.UNAUTHORIZED) {
        set({ user: null, status: 'anonymous' });
        return;
      }
      set({ user: null, status: 'error' });
    }
  },

  signIn: async (request) => {
    const user = await login(request);
    set({ user, status: 'authenticated' });
    return user;
  },

  signOut: async () => {
    try {
      await logout();
    } finally {
      set({ user: null, status: 'idle' });
    }
  },

  markAnonymous: () => set({ user: null, status: 'anonymous' }),
}));
