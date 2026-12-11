import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { storeFetch } from '@/services/api/client';
import { useAuthStore } from '@/stores/authStore';
import { formatPKR } from '@/utils/format';
import type { AuthResponse } from '@/types/store';

interface CustomerOrder {
  orderNumber: string;
  status: string;
  paymentStatus: string;
  shippingStatus: string;
  grandTotal: number;
  currency: string;
  placedAt: string;
}

export function AccountPage() {
  const { accessToken, user, setSession, clearSession } = useAuthStore();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [phone, setPhone] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const ordersQuery = useQuery({
    queryKey: ['customer-orders', accessToken],
    queryFn: () => storeFetch<CustomerOrder[]>('/store/orders', { token: accessToken }),
    enabled: Boolean(accessToken),
  });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const path = mode === 'login' ? '/auth/customer/login' : '/auth/customer/register';
      const body = mode === 'login' ? { email, password } : { firstName, lastName, email, phone, password };
      const data = await storeFetch<AuthResponse>(path, {
        method: 'POST',
        body: JSON.stringify(body),
      });
      setSession(data.accessToken, data.user);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Authentication failed');
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = async () => {
    try {
      await storeFetch('/auth/logout', { method: 'POST', token: accessToken });
    } finally {
      clearSession();
    }
  };

  if (user) {
    return (
      <div className="mx-auto max-w-3xl px-4 py-12 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between border-b border-[var(--border-soft)] pb-5">
          <div>
            <h1 className="font-serif text-3xl font-semibold">
              Welcome, {user.firstName} {user.lastName}
            </h1>
            <p className="text-xs text-[var(--text-muted)]">{user.email}</p>
          </div>
          <button
            type="button"
            onClick={handleLogout}
            className="rounded-full border border-[var(--border-soft)] px-5 py-2 text-xs font-medium hover:bg-[var(--bg-sand)] cursor-pointer"
          >
            Sign Out
          </button>
        </div>

        <h2 className="mt-8 font-serif text-2xl font-semibold">Order History</h2>
        <div className="mt-4 rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-surface)]">
          {ordersQuery.isLoading ? (
            <p className="p-6 text-xs text-[var(--text-muted)]">Loading orders...</p>
          ) : (ordersQuery.data ?? []).length === 0 ? (
            <p className="p-6 text-xs text-[var(--text-muted)]">You have not placed any orders yet.</p>
          ) : (
            <div className="divide-y divide-[var(--border-soft)]">
              {ordersQuery.data!.map((o) => (
                <div key={o.orderNumber} className="flex items-center justify-between p-4 text-xs">
                  <div>
                    <p className="font-mono font-semibold">{o.orderNumber}</p>
                    <p className="text-[var(--text-muted)]">{o.status} • {o.paymentStatus}</p>
                  </div>
                  <span className="font-semibold">{formatPKR(o.grandTotal)}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-md px-4 py-14 sm:px-6">
      <div className="rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-surface)] p-7 shadow-sm">
        <h1 className="font-serif text-3xl font-semibold text-center">
          {mode === 'login' ? 'Sign In' : 'Create Account'}
        </h1>
        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          {error && <div className="rounded-lg bg-red-50 p-3 text-xs text-red-700">{error}</div>}
          {mode === 'register' && (
            <div className="grid grid-cols-2 gap-3">
              <input required placeholder="First Name" value={firstName} onChange={(e) => setFirstName(e.target.value)} className="rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
              <input required placeholder="Last Name" value={lastName} onChange={(e) => setLastName(e.target.value)} className="rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
            </div>
          )}
          <input required type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} className="w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
          {mode === 'register' && (
            <input placeholder="Phone (+923001234567)" value={phone} onChange={(e) => setPhone(e.target.value)} className="w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
          )}
          <input required type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} className="w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-full bg-[var(--emerald)] py-3 text-xs font-semibold uppercase tracking-wider text-white cursor-pointer"
          >
            {loading ? 'Please wait...' : mode === 'login' ? 'Sign In' : 'Register'}
          </button>
        </form>
        <p className="mt-5 text-center text-xs text-[var(--text-muted)]">
          {mode === 'login' ? 'New to MEHRAAB? ' : 'Already have an account? '}
          <button
            type="button"
            onClick={() => setMode(mode === 'login' ? 'register' : 'login')}
            className="font-semibold text-[var(--emerald)] underline cursor-pointer"
          >
            {mode === 'login' ? 'Create an account' : 'Sign in'}
          </button>
        </p>
      </div>
    </div>
  );
}
