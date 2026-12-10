import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { FolderTree, Plus, Trash2 } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { useToastStore } from '@/stores/toastStore';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';

export function CategoriesPage() {
  const qc = useQueryClient();
  const pushToast = useToastStore((s) => s.push);
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');

  const query = useQuery({ queryKey: ['admin-categories'], queryFn: () => adminService.listCategories() });

  const createMut = useMutation({
    mutationFn: () => adminService.createCategory({ name, description: description || undefined }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-categories'] });
      setName('');
      setDescription('');
      pushToast({ title: 'Category created', variant: 'success' });
    },
    onError: (e) => pushToast({ title: 'Error', description: e instanceof Error ? e.message : 'Failed', variant: 'error' }),
  });

  const deleteMut = useMutation({
    mutationFn: (id: number) => adminService.deleteCategory(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-categories'] });
      pushToast({ title: 'Category deleted', variant: 'success' });
    },
  });

  return (
    <div className="space-y-6">
      <PageHeader title="Categories" description="Organize collections and product hierarchy." />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <Card className="p-5 h-fit">
          <h3 className="text-sm font-semibold">Add Category</h3>
          <form
            className="mt-4 space-y-3"
            onSubmit={(e) => {
              e.preventDefault();
              createMut.mutate();
            }}
          >
            <Input label="Name" required value={name} onChange={(e) => setName(e.target.value)} placeholder="e.g. Lawn" />
            <Input label="Description" value={description} onChange={(e) => setDescription(e.target.value)} placeholder="Optional" />
            <Button type="submit" variant="primary" loading={createMut.isPending} icon={<Plus className="h-4 w-4" />} className="w-full">
              Create Category
            </Button>
          </form>
        </Card>

        <Card className="lg:col-span-2">
          {query.isLoading ? (
            <div className="p-8 text-center text-xs text-[var(--text-muted)]">Loading categories...</div>
          ) : (query.data ?? []).length === 0 ? (
            <div className="flex flex-col items-center p-12 text-center">
              <FolderTree className="h-8 w-8 text-[var(--text-muted)]" />
              <p className="mt-3 text-sm font-medium">No categories yet</p>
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
                  {query.data!.map((c) => (
                    <tr key={c.id} className="hover:bg-[var(--bg-subtle)]/50">
                      <td className="px-5 py-3.5 font-medium">{c.name}</td>
                      <td className="px-5 py-3.5 font-mono text-[var(--text-muted)]">{c.slug}</td>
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
            </div>
          )}
        </Card>
      </div>
    </div>
  );
}
