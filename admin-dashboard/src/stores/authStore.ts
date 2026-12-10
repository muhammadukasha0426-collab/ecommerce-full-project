import { create } from 'zustand';
import type { UserSummary } from '@/types/auth';

/**
 * Keeps the short-lived access token in memory only.
 * The refresh token is stored exclusively in an HttpOnly cookie managed by the backend.
 */
interface AuthState {
  accessToken: string | null;
  user: UserSummary | null;
  isInitialized: boolean;
  setSession: (accessToken: string, user: UserSummary) => void;
  setUser: (user: UserSummary) => void;
  clearSession: () => void;
  markInitialized: () => void;
  hasPermission: (permission?: string) => boolean;
}

export const useAuthStore = create<AuthState>((set, get) => ({
  accessToken: null,
  user: null,
  isInitialized: false,
  setSession: (accessToken, user) => set({ accessToken, user, isInitialized: true }),
  setUser: (user) => set({ user }),
  clearSession: () => set({ accessToken: null, user: null, isInitialized: true }),
  markInitialized: () => set({ isInitialized: true }),
  hasPermission: (permission) => {
    if (!permission) return true;
    const user = get().user;
    if (!user) return false;
    return user.permissions.includes(permission);
  },
}));
