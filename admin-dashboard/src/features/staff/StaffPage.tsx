import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Plus, UserCog, X } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { useToastStore } from '@/stores/toastStore';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { formatDateTime } from '@/utils/format';

export function StaffPage() {
  const queryClient = useQueryClient();
  const pushToast = useToastStore((s) => s.push);
  const [page, setPage] = useState(0);
  const [modalOpen, setModalOpen] = useState(false);

  const [email, setEmail] = useState('');
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [selectedRoles, setSelectedRoles] = useState<string[]>(['ADMIN']);

  const staffQuery = useQuery({
    queryKey: ['admin-staff', page],
    queryFn: () => adminService.listStaff(page, 20),
  });

  const rolesQuery = useQuery({
    queryKey: ['admin-roles'],
    queryFn: () => adminService.listRoles(),
  });

  const createMutation = useMutation({
    mutationFn: adminService.createStaff,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-staff'] });
      pushToast({ title: 'Staff account created', variant: 'success' });
      setModalOpen(false);
      setEmail('');
      setFirstName('');
      setLastName('');
      setPhone('');
      setPassword('');
    },
    onError: (err) => {
      pushToast({
        title: 'Could not create staff account',
        description: err instanceof Error ? err.message : 'Unknown error',
        variant: 'error',
      });
    },
  });

  const toggleActiveMutation = useMutation({
    mutationFn: ({ id, active }: { id: number; active: boolean }) => adminService.updateStaff(id, { active }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-staff'] });
      pushToast({ title: 'Staff status updated', variant: 'success' });
    },
  });

  const staffRoles = (rolesQuery.data ?? []).filter((r) => r.code !== 'CUSTOMER');

  const toggleRole = (code: string) => {
    setSelectedRoles((prev) => (prev.includes(code) ? prev.filter((c) => c !== code) : [...prev, code]));
  };

  return (
    <div>
      <PageHeader
        title="Staff Management"
        description="Manage back-office staff accounts and role assignments."
        actions={
          <Button variant="primary" icon={<Plus className="h-4 w-4" />} onClick={() => setModalOpen(true)}>
            Add Staff Member
          </Button>
        }
      />

      <Card>
        {staffQuery.isLoading ? (
          <div className="p-8 text-center text-xs text-[var(--text-muted)]">Loading staff...</div>
        ) : staffQuery.isError ? (
          <div className="p-8 text-center text-xs text-red-500">
            {staffQuery.error instanceof Error ? staffQuery.error.message : 'Failed to load staff'}
          </div>
        ) : (staffQuery.data?.content ?? []).length === 0 ? (
          <div className="flex flex-col items-center justify-center p-12 text-center">
            <UserCog className="h-8 w-8 text-[var(--text-muted)]" />
            <p className="mt-3 text-sm font-medium">No staff accounts</p>
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
                  <tr>
                    <th className="px-5 py-3 font-medium">Name</th>
                    <th className="px-5 py-3 font-medium">Email</th>
                    <th className="px-5 py-3 font-medium">Roles</th>
                    <th className="px-5 py-3 font-medium">Last Login</th>
                    <th className="px-5 py-3 font-medium">Status</th>
                    <th className="px-5 py-3 font-medium text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[var(--border-subtle)]">
                  {staffQuery.data!.content.map((s) => (
                    <tr key={s.id} className="hover:bg-[var(--bg-subtle)]/50">
                      <td className="px-5 py-3.5 font-medium text-[var(--text-primary)]">
                        {s.firstName} {s.lastName}
                      </td>
                      <td className="px-5 py-3.5 text-[var(--text-secondary)]">{s.email}</td>
                      <td className="px-5 py-3.5">
                        <div className="flex flex-wrap gap-1">
                          {s.roles.map((r) => (
                            <Badge key={r} tone="gold">
                              {r}
                            </Badge>
                          ))}
                        </div>
                      </td>
                      <td className="px-5 py-3.5 text-[var(--text-muted)]">{formatDateTime(s.lastLoginAt)}</td>
                      <td className="px-5 py-3.5">
                        <Badge tone={s.active ? 'success' : 'danger'}>{s.active ? 'Active' : 'Disabled'}</Badge>
                      </td>
                      <td className="px-5 py-3.5 text-right">
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => toggleActiveMutation.mutate({ id: s.id, active: !s.active })}
                        >
                          {s.active ? 'Disable' : 'Enable'}
                        </Button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="flex items-center justify-between border-t border-[var(--border-subtle)] px-5 py-3 text-xs text-[var(--text-muted)]">
              <span>
                Page {staffQuery.data!.page + 1} of {Math.max(staffQuery.data!.totalPages, 1)}
              </span>
              <div className="flex gap-2">
                <Button variant="secondary" size="sm" disabled={staffQuery.data!.first} onClick={() => setPage((p) => p - 1)}>
                  Previous
                </Button>
                <Button variant="secondary" size="sm" disabled={staffQuery.data!.last} onClick={() => setPage((p) => p + 1)}>
                  Next
                </Button>
              </div>
            </div>
          </>
        )}
      </Card>

      {modalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <div className="w-full max-w-lg rounded-2xl border border-[var(--border-subtle)] bg-[var(--bg-surface)] p-6 shadow-xl">
            <div className="flex items-center justify-between border-b border-[var(--border-subtle)] pb-3">
              <h2 className="font-serif text-xl font-semibold">Create Staff Account</h2>
              <button type="button" onClick={() => setModalOpen(false)} className="cursor-pointer text-[var(--text-muted)]">
                <X className="h-4 w-4" />
              </button>
            </div>
            <form
              className="mt-4 space-y-3"
              onSubmit={(e) => {
                e.preventDefault();
                createMutation.mutate({
                  email,
                  firstName,
                  lastName,
                  phone: phone || undefined,
                  password,
                  roleCodes: selectedRoles,
                });
              }}
            >
              <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                <Input label="First Name" required value={firstName} onChange={(e) => setFirstName(e.target.value)} />
                <Input label="Last Name" required value={lastName} onChange={(e) => setLastName(e.target.value)} />
              </div>
              <Input label="Email" type="email" required value={email} onChange={(e) => setEmail(e.target.value)} />
              <Input label="Phone (optional)" placeholder="+923001234567" value={phone} onChange={(e) => setPhone(e.target.value)} />
              <Input
                label="Password"
                type="password"
                required
                hint="Min 8 chars, uppercase, lowercase, digit & special char"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
              <div>
                <p className="mb-1.5 text-xs font-medium text-[var(--text-secondary)]">Roles</p>
                <div className="flex flex-wrap gap-2">
                  {staffRoles.map((r) => (
                    <button
                      key={r.code}
                      type="button"
                      onClick={() => toggleRole(r.code)}
                      className={`rounded-full border px-3 py-1 text-xs cursor-pointer ${
                        selectedRoles.includes(r.code)
                          ? 'border-[var(--accent-gold)] bg-[var(--accent-gold-soft)] text-[var(--accent-gold)]'
                          : 'border-[var(--border-subtle)] text-[var(--text-secondary)]'
                      }`}
                    >
                      {r.code}
                    </button>
                  ))}
                </div>
              </div>
              <div className="flex justify-end gap-2 pt-3">
                <Button type="button" variant="secondary" onClick={() => setModalOpen(false)}>
                  Cancel
                </Button>
                <Button type="submit" variant="primary" loading={createMutation.isPending}>
                  Create Staff
                </Button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
