import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Award, Plus, Trash2 } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { useToastStore } from '@/stores/toastStore';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';

export function BrandsPage() {
  const qc = useQueryClient();
  const pushToast = useToastStore((s) => s.push);
  const [name, setName] = useState('');

  const query = useQuery({ queryKey: ['admin-brands'], queryFn: () => adminService.listBrands() });

  const createMut = useMutation({
    mutationFn: () => adminService.createBrand({ name }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-brands'] });
      setName('');
      pushToast({ title: 'Brand created', variant: 'success' });
    },
    onError: (e) => pushToast({ title: 'Error', description: e instanceof Error ? e.message : 'Failed', variant: 'error' }),
  });

  const deleteMut = useMutation({
    mutationFn: (id: number) => adminService.deleteBrand(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-brands'] });
      pushToast({ title: 'Brand deleted', variant: 'success' });
    },
  });

  return (
    <div className="space-y-6">
      <PageHeader title="Brands" description="Manage designer labels and house brands." />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <Card className="p-5 h-fit">
          <h3 className="text-sm font-semibold">Add Brand</h3>
          <form
            className="mt-4 space-y-3"
            onSubmit={(e) => {
              e.preventDefault();
              createMut.mutate();
            }}
          >
            <Input label="Brand Name" required value={name} onChange={(e) => setName(e.target.value)} placeholder="e.g. MEHRAAB" />
            <Button type="submit" variant="primary" loading={createMut.isPending} icon={<Plus className="h-4 w-4" />} className="w-full">
              Create Brand
            </Button>
          </form>
        </Card>

        <Card className="lg:col-span-2">
          {query.isLoading ? (
            <div className="p-8 text-center text-xs text-[var(--text-muted)]">Loading brands...</div>
          ) : (query.data ?? []).length === 0 ? (
            <div className="flex flex-col items-center p-12 text-center">
              <Award className="h-8 w-8 text-[var(--text-muted)]" />
              <p className="mt-3 text-sm font-medium">No brands yet</p>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
                  <tr>
                    <th className="px-5 py-3 font-medium">Name</th>
                    <th className="px-5 py-3 font-medium">Slug</th>
                    <th className="px-5 py-3 font-medium">Status</th>
                    <th className="px-5 py-3 font-medium text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[var(--border-subtle)]">
                  {query.data!.map((b) => (
                    <tr key={b.id} className="hover:bg-[var(--bg-subtle)]/50">
                      <td className="px-5 py-3.5 font-medium">{b.name}</td>
                      <td className="px-5 py-3.5 font-mono text-[var(--text-muted)]">{b.slug}</td>
                      <td className="px-5 py-3.5"><Badge tone={b.active ? 'success' : 'neutral'}>{b.active ? 'Active' : 'Inactive'}</Badge></td>
                      <td className="px-5 py-3.5 text-right">
                        <Button variant="ghost" size="sm" icon={<Trash2 className="h-3.5 w-3.5" />} onClick={() => deleteMut.mutate(b.id)}>
                          Delete
                        </Button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>
      </div>
    </div>
  );
}
