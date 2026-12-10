import { useEffect, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { adminService } from '@/services/admin/adminService';
import { useToastStore } from '@/stores/toastStore';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';

export function SettingsPage() {
  const qc = useQueryClient();
  const pushToast = useToastStore((s) => s.push);
  const [storeName, setStoreName] = useState('MEHRAAB');
  const [currency, setCurrency] = useState('PKR');
  const [country, setCountry] = useState('PK');

  const query = useQuery({ queryKey: ['admin-settings-store'], queryFn: () => adminService.getSettings('store') });

  useEffect(() => {
    if (!query.data) return;
    for (const s of query.data) {
      if (s.key === 'store.name') setStoreName(s.value);
      if (s.key === 'store.currency') setCurrency(s.value);
      if (s.key === 'store.country') setCountry(s.value);
    }
  }, [query.data]);

  const saveMut = useMutation({
    mutationFn: () => adminService.updateSettings('store', { 'store.name': storeName, 'store.currency': currency, 'store.country': country }),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin-settings-store'] });
      pushToast({ title: 'Settings saved', variant: 'success' });
    },
    onError: (e) => pushToast({ title: 'Save failed', description: e instanceof Error ? e.message : 'Error', variant: 'error' }),
  });

  return (
    <div className="space-y-6">
      <PageHeader title="Store Settings" description="General store configuration persisted in store_settings." />
      <Card className="max-w-xl p-6">
        <form
          className="space-y-4"
          onSubmit={(e) => {
            e.preventDefault();
            saveMut.mutate();
          }}
        >
          <Input label="Store Name" value={storeName} onChange={(e) => setStoreName(e.target.value)} />
          <Input label="Currency" value={currency} onChange={(e) => setCurrency(e.target.value)} />
          <Input label="Country" value={country} onChange={(e) => setCountry(e.target.value)} />
          <Button type="submit" variant="primary" loading={saveMut.isPending}>
            Save Settings
          </Button>
        </form>
      </Card>
    </div>
  );
}
