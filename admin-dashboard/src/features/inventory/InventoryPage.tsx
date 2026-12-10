import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Boxes } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { useToastStore } from '@/stores/toastStore';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { formatDateTime } from '@/utils/format';

export function InventoryPage() {
  const qc = useQueryClient();
  const pushToast = useToastStore((s) => s.push);
  const [tab, setTab] = useState<'all' | 'low' | 'movements'>('all');
  const [adjustId, setAdjustId] = useState<number | null>(null);
  const [delta, setDelta] = useState('0');
  const [reason, setReason] = useState('');

  const invQuery = useQuery({ queryKey: ['admin-inventory'], queryFn: () => adminService.listInventory(0, 50) });
  const lowQuery = useQuery({ queryKey: ['admin-inventory-low'], queryFn: () => adminService.listLowStock(), enabled: tab === 'low' });
  const movQuery = useQuery({ queryKey: ['admin-inventory-mov'], queryFn: () => adminService.recentMovements(), enabled: tab === 'movements' });

  const adjustMut = useMutation({
    mutationFn: () => adminService.adjustStock(adjustId!, Number(delta), reason),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-inventory'] });
      qc.invalidateQueries({ queryKey: ['admin-inventory-low'] });
      qc.invalidateQueries({ queryKey: ['admin-inventory-mov'] });
      setAdjustId(null);
      setDelta('0');
      setReason('');
      pushToast({ title: 'Stock adjusted', variant: 'success' });
    },
    onError: (e) => pushToast({ title: 'Adjustment failed', description: e instanceof Error ? e.message : 'Error', variant: 'error' }),
  });

  return (
    <div className="space-y-6">
      <PageHeader
        title="Inventory"
        description="Warehouse stock levels, low-stock alerts, and immutable stock movement ledger."
        actions={
          <div className="inline-flex rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-surface)] p-0.5">
            {([['all', 'All Stock'], ['low', 'Low Stock'], ['movements', 'Movements']] as const).map(([k, label]) => (
              <button
                key={k}
                type="button"
                onClick={() => setTab(k)}
                className={`rounded-md px-3 py-1.5 text-xs font-medium cursor-pointer ${
                  tab === k ? 'bg-[var(--text-primary)] text-[var(--bg-canvas)]' : 'text-[var(--text-secondary)]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>
        }
      />

      <Card>
        {tab === 'movements' ? (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
                <tr>
                  <th className="px-5 py-3 font-medium">Type</th>
                  <th className="px-5 py-3 font-medium">Delta</th>
                  <th className="px-5 py-3 font-medium">Balance After</th>
                  <th className="px-5 py-3 font-medium">Reason</th>
                  <th className="px-5 py-3 font-medium">Timestamp</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[var(--border-subtle)]">
                {(movQuery.data ?? []).map((m) => (
                  <tr key={m.id}>
                    <td className="px-5 py-3"><Badge tone="gold">{m.movementType}</Badge></td>
                    <td className="px-5 py-3 font-mono">{m.quantityDelta > 0 ? `+${m.quantityDelta}` : m.quantityDelta}</td>
                    <td className="px-5 py-3 font-mono">{m.balanceAfter}</td>
                    <td className="px-5 py-3 text-[var(--text-muted)]">{m.reason || '—'}</td>
                    <td className="px-5 py-3 text-[var(--text-muted)]">{formatDateTime(m.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (invQuery.data?.content ?? []).length === 0 && tab === 'all' ? (
          <div className="flex flex-col items-center p-12 text-center">
            <Boxes className="h-8 w-8 text-[var(--text-muted)]" />
            <p className="mt-3 text-sm font-medium">No inventory items yet</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
                <tr>
                  <th className="px-5 py-3 font-medium">Product</th>
                  <th className="px-5 py-3 font-medium">SKU</th>
                  <th className="px-5 py-3 font-medium">Warehouse</th>
                  <th className="px-5 py-3 font-medium">Available</th>
                  <th className="px-5 py-3 font-medium text-right">Adjust</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[var(--border-subtle)]">
                {(tab === 'low' ? (lowQuery.data ?? []) : (invQuery.data?.content ?? [])).map((i) => (
                  <tr key={i.id} className="hover:bg-[var(--bg-subtle)]/50">
                    <td className="px-5 py-3.5 font-medium">{i.productName}</td>
                    <td className="px-5 py-3.5 font-mono text-[var(--text-muted)]">{i.sku}</td>
                    <td className="px-5 py-3.5">{i.warehouseCode}</td>
                    <td className="px-5 py-3.5">
                      <Badge tone={i.available <= i.lowStockThreshold ? 'warning' : 'success'}>{i.available}</Badge>
                    </td>
                    <td className="px-5 py-3.5 text-right">
                      <Button variant="ghost" size="sm" onClick={() => setAdjustId(i.id)}>
                        Adjust
                      </Button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      {adjustId !== null && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className="w-full max-w-sm rounded-2xl border border-[var(--border-subtle)] bg-[var(--bg-surface)] p-6">
            <h3 className="font-serif text-lg font-semibold">Adjust Stock</h3>
            <form
              className="mt-4 space-y-3"
              onSubmit={(e) => {
                e.preventDefault();
                adjustMut.mutate();
              }}
            >
              <Input label="Quantity Delta (e.g. 10 or -2)" type="number" required value={delta} onChange={(e) => setDelta(e.target.value)} />
              <Input label="Reason" required value={reason} onChange={(e) => setReason(e.target.value)} placeholder="Restock / Damage" />
              <div className="flex justify-end gap-2 pt-2">
                <Button type="button" variant="secondary" onClick={() => setAdjustId(null)}>Cancel</Button>
                <Button type="submit" variant="primary" loading={adjustMut.isPending}>Save</Button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
