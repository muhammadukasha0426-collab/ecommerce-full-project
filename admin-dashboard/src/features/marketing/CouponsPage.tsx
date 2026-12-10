import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, Trash2 } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { useToastStore } from '@/stores/toastStore';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';

export function CouponsPage() {
  const qc = useQueryClient();
  const pushToast = useToastStore((s) => s.push);
  const [code, setCode] = useState('');
  const [discountType, setDiscountType] = useState('PERCENT');
  const [value, setValue] = useState('10');

  const query = useQuery({ queryKey: ['admin-coupons'], queryFn: () => adminService.listCoupons() });

  const createMut = useMutation({
    mutationFn: () => adminService.createCoupon({ code, discountType, value: Number(value) }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-coupons'] });
      setCode('');
      pushToast({ title: 'Coupon created', variant: 'success' });
    },
    onError: (e) => pushToast({ title: 'Error', description: e instanceof Error ? e.message : 'Failed', variant: 'error' }),
  });

  const deleteMut = useMutation({
    mutationFn: (id: number) => adminService.deleteCoupon(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-coupons'] });
      pushToast({ title: 'Coupon deleted', variant: 'success' });
    },
  });

  return (
    <div className="space-y-6">
      <PageHeader title="Coupons" description="Manage promotional discount codes." />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <Card className="p-5 h-fit">
          <h3 className="text-sm font-semibold">Create Coupon</h3>
          <form
            className="mt-4 space-y-3"
            onSubmit={(e) => {
              e.preventDefault();
              createMut.mutate();
            }}
          >
            <Input label="Code" required value={code} onChange={(e) => setCode(e.target.value)} placeholder="EID20" />
            <div>
              <label className="block text-xs font-medium text-[var(--text-secondary)]">Discount Type</label>
              <select
                value={discountType}
                onChange={(e) => setDiscountType(e.target.value)}
                className="mt-1 w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-surface)] px-3 py-2 text-sm"
              >
                <option value="PERCENT">PERCENT</option>
                <option value="FIXED">FIXED (PKR)</option>
                <option value="FREE_SHIPPING">FREE_SHIPPING</option>
              </select>
            </div>
            <Input label="Value" type="number" required value={value} onChange={(e) => setValue(e.target.value)} />
            <Button type="submit" variant="primary" loading={createMut.isPending} icon={<Plus className="h-4 w-4" />} className="w-full">
              Create Coupon
            </Button>
          </form>
        </Card>

        <Card className="lg:col-span-2 overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
              <tr>
                <th className="px-5 py-3 font-medium">Code</th>
                <th className="px-5 py-3 font-medium">Type</th>
                <th className="px-5 py-3 font-medium">Value</th>
                <th className="px-5 py-3 font-medium">Status</th>
                <th className="px-5 py-3 font-medium text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[var(--border-subtle)]">
              {(query.data ?? []).map((c) => (
                <tr key={c.id}>
                  <td className="px-5 py-3.5 font-mono font-semibold">{c.code}</td>
                  <td className="px-5 py-3.5">{c.discountType}</td>
                  <td className="px-5 py-3.5">{c.value}</td>
                  <td className="px-5 py-3.5"><Badge tone={c.active ? 'success' : 'neutral'}>{c.active ? 'Active' : 'Inactive'}</Badge></td>
                  <td className="px-5 py-3.5 text-right">
                    <Button variant="ghost" size="sm" icon={<Trash2 className="h-3.5 w-3.5" />} onClick={() => deleteMut.mutate(c.id)}>
                      Delete
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      </div>
    </div>
  );
}
