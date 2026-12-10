import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { ShoppingBag } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { formatDate, formatPKR } from '@/utils/format';

export function OrdersPage() {
  const [page, setPage] = useState(0);
  const [status, setStatus] = useState('ALL');

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['admin-orders', page, status],
    queryFn: () => adminService.listOrders(page, 20, status),
  });

  const orders = data?.content ?? [];

  return (
    <div>
      <PageHeader
        title="Orders"
        description="Track customer and guest orders, COD payments, and fulfilment."
        actions={
          <div className="flex flex-wrap gap-1.5">
            {['ALL', 'PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED'].map((st) => (
              <button
                key={st}
                type="button"
                onClick={() => {
                  setStatus(st);
                  setPage(0);
                }}
                className={`rounded-lg px-3 py-1.5 text-xs font-medium cursor-pointer ${
                  status === st
                    ? 'bg-[var(--text-primary)] text-[var(--bg-canvas)]'
                    : 'bg-[var(--bg-surface)] border border-[var(--border-subtle)] text-[var(--text-secondary)]'
                }`}
              >
                {st}
              </button>
            ))}
          </div>
        }
      />

      <Card>
        {isLoading ? (
          <div className="p-8 text-center text-xs text-[var(--text-muted)]">Loading orders...</div>
        ) : isError ? (
          <div className="p-8 text-center text-xs text-red-500">
            {error instanceof Error ? error.message : 'Failed to load orders'}
          </div>
        ) : orders.length === 0 ? (
          <div className="flex flex-col items-center justify-center p-12 text-center">
            <ShoppingBag className="h-8 w-8 text-[var(--text-muted)]" />
            <p className="mt-3 text-sm font-medium">No orders found</p>
            <p className="mt-1 text-xs text-[var(--text-muted)]">Orders placed from the online store will appear here.</p>
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
                  <tr>
                    <th className="px-5 py-3 font-medium">Order #</th>
                    <th className="px-5 py-3 font-medium">Contact</th>
                    <th className="px-5 py-3 font-medium">Date</th>
                    <th className="px-5 py-3 font-medium">Total</th>
                    <th className="px-5 py-3 font-medium">Payment</th>
                    <th className="px-5 py-3 font-medium">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[var(--border-subtle)]">
                  {orders.map((o) => (
                    <tr key={o.id} className="hover:bg-[var(--bg-subtle)]/50">
                      <td className="px-5 py-3.5 font-mono font-medium text-[var(--text-primary)]">{o.orderNumber}</td>
                      <td className="px-5 py-3.5 text-[var(--text-secondary)]">{o.contactEmail}</td>
                      <td className="px-5 py-3.5 text-[var(--text-muted)]">{formatDate(o.placedAt)}</td>
                      <td className="px-5 py-3.5 font-medium">{formatPKR(o.grandTotal)}</td>
                      <td className="px-5 py-3.5">
                        <Badge tone="neutral">{o.paymentStatus}</Badge>
                      </td>
                      <td className="px-5 py-3.5">
                        <Badge tone={o.status === 'DELIVERED' ? 'success' : 'gold'}>{o.status}</Badge>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <div className="flex items-center justify-between border-t border-[var(--border-subtle)] px-5 py-3 text-xs text-[var(--text-muted)]">
              <span>
                Page {(data?.page ?? 0) + 1} of {Math.max(data?.totalPages ?? 1, 1)}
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
