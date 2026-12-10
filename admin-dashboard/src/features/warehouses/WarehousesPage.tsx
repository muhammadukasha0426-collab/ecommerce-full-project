import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { useToastStore } from '@/stores/toastStore';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';

export function WarehousesPage() {
  const qc = useQueryClient();
  const pushToast = useToastStore((s) => s.push);
  const [code, setCode] = useState('');
  const [name, setName] = useState('');
  const [city, setCity] = useState('');

  const query = useQuery({ queryKey: ['admin-warehouses'], queryFn: () => adminService.listWarehouses() });

  const createMut = useMutation({
    mutationFn: () => adminService.createWarehouse({ code, name, city: city || undefined }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-warehouses'] });
      setCode('');
      setName('');
      setCity('');
      pushToast({ title: 'Warehouse created', variant: 'success' });
    },
    onError: (e) => pushToast({ title: 'Error', description: e instanceof Error ? e.message : 'Failed', variant: 'error' }),
  });

  return (
    <div className="space-y-6">
      <PageHeader title="Warehouses" description="Multi-warehouse fulfilment locations." />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <Card className="p-5 h-fit">
          <h3 className="text-sm font-semibold">Add Warehouse</h3>
          <form
            className="mt-4 space-y-3"
            onSubmit={(e) => {
              e.preventDefault();
              createMut.mutate();
            }}
          >
            <Input label="Code" required value={code} onChange={(e) => setCode(e.target.value)} placeholder="LHR-01" />
            <Input label="Name" required value={name} onChange={(e) => setName(e.target.value)} placeholder="Lahore Fulfilment" />
            <Input label="City" value={city} onChange={(e) => setCity(e.target.value)} placeholder="Lahore" />
            <Button type="submit" variant="primary" loading={createMut.isPending} icon={<Plus className="h-4 w-4" />} className="w-full">
              Create Warehouse
            </Button>
          </form>
        </Card>

        <Card className="lg:col-span-2 overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
              <tr>
                <th className="px-5 py-3 font-medium">Code</th>
                <th className="px-5 py-3 font-medium">Name</th>
                <th className="px-5 py-3 font-medium">City</th>
                <th className="px-5 py-3 font-medium">Default</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[var(--border-subtle)]">
              {(query.data ?? []).map((w) => (
                <tr key={w.id}>
                  <td className="px-5 py-3.5 font-mono font-medium">{w.code}</td>
                  <td className="px-5 py-3.5">{w.name}</td>
                  <td className="px-5 py-3.5 text-[var(--text-muted)]">{w.city || '—'}</td>
                  <td className="px-5 py-3.5">{w.isDefault ? <Badge tone="gold">DEFAULT</Badge> : '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      </div>
    </div>
  );
}
