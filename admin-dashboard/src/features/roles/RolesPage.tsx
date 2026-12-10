import { useQuery } from '@tanstack/react-query';
import { ShieldCheck } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card, CardHeader } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';

export function RolesPage() {
  const rolesQuery = useQuery({
    queryKey: ['admin-roles'],
    queryFn: () => adminService.listRoles(),
  });

  const permsQuery = useQuery({
    queryKey: ['admin-permissions'],
    queryFn: () => adminService.listPermissions(),
  });

  return (
    <div>
      <PageHeader
        title="Roles & Permissions"
        description="System RBAC matrix loaded from GET /api/v1/admin/roles and /permissions."
      />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2 space-y-4">
          {rolesQuery.isLoading ? (
            <Card className="p-8 text-center text-xs text-[var(--text-muted)]">Loading roles...</Card>
          ) : (
            (rolesQuery.data ?? []).map((role) => (
              <Card key={role.id}>
                <CardHeader
                  title={role.name}
                  description={role.description || role.code}
                  action={<Badge tone="gold">{role.code}</Badge>}
                />
                <div className="flex flex-wrap gap-1.5 p-5">
                  {role.permissions.length === 0 ? (
                    <span className="text-xs text-[var(--text-muted)]">Ownership-based storefront access</span>
                  ) : (
                    role.permissions.map((p) => (
                      <Badge key={p} tone="neutral">
                        {p}
                      </Badge>
                    ))
                  )}
                </div>
              </Card>
            ))
          )}
        </div>

        <Card className="h-fit">
          <CardHeader
            title="All Permissions"
            description="Granular backend authorities"
            action={<ShieldCheck className="h-4 w-4 text-[var(--accent-gold)]" />}
          />
          <div className="divide-y divide-[var(--border-subtle)] max-h-[600px] overflow-y-auto">
            {(permsQuery.data ?? []).map((p) => (
              <div key={p.id} className="px-5 py-3">
                <p className="font-mono text-xs font-medium text-[var(--text-primary)]">{p.code}</p>
                <p className="mt-0.5 text-[11px] text-[var(--text-muted)]">
                  {p.module} — {p.description}
                </p>
              </div>
            ))}
          </div>
        </Card>
      </div>
    </div>
  );
}
