import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Search, Users } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { formatDate } from '@/utils/format';

export function CustomersPage() {
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');

  const { data, isLoading, isError, error, refetch } = useQuery({
    queryKey: ['admin-customers', page],
    queryFn: () => adminService.listCustomers(page, 20),
  });

  const filtered = (data?.content ?? []).filter((c) => {
    if (!search.trim()) return true;
    const q = search.toLowerCase();
    return (
      c.email.toLowerCase().includes(q) ||
      `${c.firstName} ${c.lastName}`.toLowerCase().includes(q) ||
      (c.phone ?? '').includes(q)
    );
  });

  return (
    <div>
      <PageHeader
        title="Customers"
        description="Registered storefront customer accounts from GET /api/v1/admin/customers."
        actions={
          <div className="relative w-64">
            <Search className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[var(--text-muted)]" />
            <input
              type="search"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Filter by name, email, phone..."
              className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-surface)] py-2 pl-8 pr-3 text-xs text-[var(--text-primary)] focus:border-[var(--accent-gold)] focus:outline-none"
            />
          </div>
        }
      />

      <Card>
        {isLoading ? (
          <div className="p-8 text-center text-xs text-[var(--text-muted)]">Loading customers...</div>
        ) : isError ? (
          <div className="p-8 text-center">
            <p className="text-xs text-red-500">{error instanceof Error ? error.message : 'Failed to load customers'}</p>
            <Button variant="secondary" size="sm" className="mt-3" onClick={() => refetch()}>
              Retry
            </Button>
          </div>
        ) : filtered.length === 0 ? (
          <div className="flex flex-col items-center justify-center p-12 text-center">
            <Users className="h-8 w-8 text-[var(--text-muted)]" />
            <p className="mt-3 text-sm font-medium text-[var(--text-primary)]">No customers found</p>
            <p className="mt-1 text-xs text-[var(--text-muted)]">
              Registered storefront customers will appear here.
            </p>
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
                  <tr>
                    <th className="px-5 py-3 font-medium">Customer</th>
                    <th className="px-5 py-3 font-medium">Email</th>
                    <th className="px-5 py-3 font-medium">Phone</th>
                    <th className="px-5 py-3 font-medium">Status</th>
                    <th className="px-5 py-3 font-medium">Joined</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[var(--border-subtle)]">
                  {filtered.map((c) => (
                    <tr key={c.id} className="hover:bg-[var(--bg-subtle)]/50">
                      <td className="px-5 py-3.5 font-medium text-[var(--text-primary)]">
                        {c.firstName} {c.lastName}
                      </td>
                      <td className="px-5 py-3.5 text-[var(--text-secondary)]">{c.email}</td>
                      <td className="px-5 py-3.5 font-mono text-[var(--text-secondary)]">{c.phone || '—'}</td>
                      <td className="px-5 py-3.5">
                        <Badge tone={c.active ? 'success' : 'danger'}>{c.active ? 'Active' : 'Disabled'}</Badge>
                      </td>
                      <td className="px-5 py-3.5 text-[var(--text-muted)]">{formatDate(c.createdAt)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="flex items-center justify-between border-t border-[var(--border-subtle)] px-5 py-3 text-xs text-[var(--text-muted)]">
              <span>
                Page {(data?.page ?? 0) + 1} of {Math.max(data?.totalPages ?? 1, 1)} ({data?.totalElements ?? 0} total)
              </span>
              <div className="flex gap-2">
                <Button variant="secondary" size="sm" disabled={data?.first} onClick={() => setPage((p) => p - 1)}>
                  Previous
                </Button>
                <Button variant="secondary" size="sm" disabled={data?.last} onClick={() => setPage((p) => p + 1)}>
                  Next
                </Button>
              </div>
            </div>
          </>
        )}
      </Card>
    </div>
  );
}
