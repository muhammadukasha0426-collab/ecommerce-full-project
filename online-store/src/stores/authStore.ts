import { create } from 'zustand';
import type { UserSummary } from '@/types/store';

interface AuthState {
  accessToken: string | null;
  user: UserSummary | null;
  setSession: (accessToken: string, user: UserSummary) => void;
  clearSession: () => void;
}

export const useAuthStore = create<AuthState>((set) => ({
  accessToken: null,
  user: null,
  setSession: (accessToken, user) => set({ accessToken, user }),
  clearSession: () => set({ accessToken: null, user: null }),
}));
