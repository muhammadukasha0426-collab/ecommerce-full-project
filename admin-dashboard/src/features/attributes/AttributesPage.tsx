import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { useToastStore } from '@/stores/toastStore';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card, CardHeader } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';

export function AttributesPage() {
  const qc = useQueryClient();
  const pushToast = useToastStore((s) => s.push);
  const [colorName, setColorName] = useState('');
  const [hexCode, setHexCode] = useState('#0B6B4F');

  const colorsQuery = useQuery({ queryKey: ['admin-colors'], queryFn: () => adminService.listColors() });
  const sizesQuery = useQuery({ queryKey: ['admin-sizes'], queryFn: () => adminService.listSizes() });

  const createColorMut = useMutation({
    mutationFn: () => adminService.createColor({ name: colorName, hexCode }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-colors'] });
      setColorName('');
      pushToast({ title: 'Color added', variant: 'success' });
    },
    onError: (e) => pushToast({ title: 'Error', description: e instanceof Error ? e.message : 'Failed', variant: 'error' }),
  });

  return (
    <div className="space-y-6">
      <PageHeader title="Colors & Sizes" description="Manage reusable color palette and standard garment sizes." />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <Card>
          <CardHeader title="Color Palette" description="Used across product variants" />
          <div className="p-5 space-y-4">
            <form
              className="flex flex-wrap items-end gap-3"
              onSubmit={(e) => {
                e.preventDefault();
                createColorMut.mutate();
              }}
            >
              <input type="color" value={hexCode} onChange={(e) => setHexCode(e.target.value)} className="h-9 w-10 rounded border border-[var(--border-subtle)] cursor-pointer" />
              <div className="flex-1 min-w-[140px]">
                <Input label="Color Name" required value={colorName} onChange={(e) => setColorName(e.target.value)} placeholder="Emerald" />
              </div>
              <Button type="submit" variant="primary" loading={createColorMut.isPending} icon={<Plus className="h-4 w-4" />}>
                Add Color
              </Button>
            </form>

            <div className="flex flex-wrap gap-2 pt-2">
              {(colorsQuery.data ?? []).map((c) => (
                <div key={c.id} className="inline-flex items-center gap-2 rounded-full border border-[var(--border-subtle)] px-3 py-1.5 text-xs">
                  <span className="h-3.5 w-3.5 rounded-full border border-black/10" style={{ backgroundColor: c.hexCode }} />
                  <span className="font-medium">{c.name}</span>
                  <span className="font-mono text-[10px] text-[var(--text-muted)]">{c.hexCode}</span>
                </div>
              ))}
            </div>
          </div>
        </Card>

        <Card>
          <CardHeader title="Garment Sizes" description="Seeded standard Pakistani sizing" />
          <div className="flex flex-wrap gap-2 p-5">
            {(sizesQuery.data ?? []).map((s) => (
              <Badge key={s.id} tone="gold">
                {s.code} — {s.label}
              </Badge>
            ))}
          </div>
        </Card>
      </div>
    </div>
  );
}
