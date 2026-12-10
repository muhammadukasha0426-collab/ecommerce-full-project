import { apiRequest, refreshAccessToken } from '@/services/api/client';
import { useAuthStore } from '@/stores/authStore';
import type { AuthResponse, LoginRequest, UserSummary } from '@/types/auth';

export const authService = {
  async login(credentials: LoginRequest): Promise<AuthResponse> {
    const data = await apiRequest<AuthResponse>('/auth/admin/login', {
      method: 'POST',
      body: JSON.stringify(credentials),
      skipAuth: true,
    });
    useAuthStore.getState().setSession(data.accessToken, data.user);
    return data;
  },

  async refresh(): Promise<string | null> {
    return refreshAccessToken();
  },

  async me(): Promise<UserSummary> {
    const user = await apiRequest<UserSummary>('/auth/me');
    useAuthStore.getState().setUser(user);
    return user;
  },

  async logout(): Promise<void> {
    try {
      await apiRequest<void>('/auth/logout', { method: 'POST' });
    } finally {
      useAuthStore.getState().clearSession();
    }
  },
};
