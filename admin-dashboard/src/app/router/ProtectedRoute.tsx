import type { ReactNode } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuthStore } from '@/stores/authStore';

export function ProtectedRoute({
  children,
  permission,
}: {
  children: ReactNode;
  permission?: string;
}) {
  const location = useLocation();
  const { accessToken, user, isInitialized, hasPermission } = useAuthStore();

  if (!isInitialized) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-[var(--bg-canvas)]">
        <div className="flex flex-col items-center gap-3">
          <div className="h-7 w-7 animate-spin rounded-full border-2 border-[var(--accent-gold)] border-t-transparent" />
          <p className="text-xs tracking-widest uppercase text-[var(--text-muted)]">MEHRAAB Atelier</p>
        </div>
      </div>
    );
  }

  if (!accessToken || !user) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (permission && !hasPermission(permission)) {
    return (
      <div className="flex min-h-[60vh] flex-col items-center justify-center text-center px-4">
        <h2 className="font-serif text-2xl font-semibold text-[var(--text-primary)]">Access Restricted</h2>
        <p className="mt-2 max-w-md text-sm text-[var(--text-secondary)]">
          Your account does not have the <code className="font-mono text-xs">{permission}</code> permission
          required to view this section.
        </p>
      </div>
    );
  }

  return <>{children}</>;
}
