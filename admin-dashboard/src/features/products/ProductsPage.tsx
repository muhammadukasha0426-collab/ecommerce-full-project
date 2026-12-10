import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { Box, Package, Plus, Search } from 'lucide-react';
import { adminService } from '@/services/admin/adminService';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { formatPKR } from '@/utils/format';

export function ProductsPage() {
  const [page, setPage] = useState(0);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['admin-products', page, search, statusFilter],
    queryFn: () => adminService.listProducts(page, 20, search, statusFilter),
  });

  const products = data?.content ?? [];

  return (
    <div>
      <PageHeader
        title="Products"
        description="Manage luxury collections, color variants, SKUs, and 3D assets."
        actions={
          <Link to="/products/new">
            <Button variant="primary" icon={<Plus className="h-4 w-4" />}>
              Add Product
            </Button>
          </Link>
        }
      />

      <Card>
        <div className="flex flex-col gap-3 border-b border-[var(--border-subtle)] p-4 sm:flex-row sm:items-center sm:justify-between">
          <div className="relative w-full sm:w-72">
            <Search className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[var(--text-muted)]" />
            <input
              type="search"
              value={search}
              onChange={(e) => {
                setSearch(e.target.value);
                setPage(0);
              }}
              placeholder="Search product name..."
              className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-subtle)] py-2 pl-8 pr-3 text-xs focus:border-[var(--accent-gold)] focus:outline-none"
            />
          </div>
          <div className="flex gap-2">
            {['ALL', 'PUBLISHED', 'DRAFT', 'ARCHIVED'].map((st) => (
              <button
                key={st}
                type="button"
                onClick={() => {
                  setStatusFilter(st);
                  setPage(0);
                }}
                className={`rounded-lg px-3 py-1.5 text-xs font-medium cursor-pointer ${
                  statusFilter === st
                    ? 'bg-[var(--text-primary)] text-[var(--bg-canvas)]'
                    : 'bg-[var(--bg-subtle)] text-[var(--text-secondary)]'
                }`}
              >
                {st}
              </button>
            ))}
          </div>
        </div>

        {isLoading ? (
          <div className="p-8 text-center text-xs text-[var(--text-muted)]">Loading products...</div>
        ) : isError ? (
          <div className="p-8 text-center text-xs text-red-500">
            {error instanceof Error ? error.message : 'Failed to load products'}
          </div>
        ) : products.length === 0 ? (
          <div className="flex flex-col items-center justify-center p-12 text-center">
            <Package className="h-8 w-8 text-[var(--text-muted)]" />
            <p className="mt-3 text-sm font-medium">No products found</p>
            <p className="mt-1 text-xs text-[var(--text-muted)]">Create your first product to populate the catalog.</p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
                <tr>
                  <th className="px-5 py-3 font-medium">Product</th>
                  <th className="px-5 py-3 font-medium">Slug</th>
                  <th className="px-5 py-3 font-medium">Category</th>
                  <th className="px-5 py-3 font-medium">Base Price</th>
                  <th className="px-5 py-3 font-medium">3D</th>
                  <th className="px-5 py-3 font-medium">Status</th>
                  <th className="px-5 py-3 font-medium text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[var(--border-subtle)]">
                {products.map((p) => (
                  <tr key={p.id} className="hover:bg-[var(--bg-subtle)]/50">
                    <td className="px-5 py-3.5 font-medium text-[var(--text-primary)]">{p.name}</td>
                    <td className="px-5 py-3.5 font-mono text-[var(--text-muted)]">{p.slug}</td>
                    <td className="px-5 py-3.5 text-[var(--text-secondary)]">{p.categoryName || '—'}</td>
                    <td className="px-5 py-3.5 font-medium">{formatPKR(p.basePrice)}</td>
                    <td className="px-5 py-3.5">
                      {p.has3d ? (
                        <Badge tone="gold">
                          <Box className="mr-1 h-3 w-3" /> GLB
                        </Badge>
                      ) : (
                        <span className="text-[var(--text-muted)]">—</span>
                      )}
                    </td>
                    <td className="px-5 py-3.5">
                      <Badge tone={p.status === 'PUBLISHED' ? 'success' : 'neutral'}>{p.status}</Badge>
                    </td>
                    <td className="px-5 py-3.5 text-right">
                      <Link to={`/products/${p.id}/edit`}>
                        <Button variant="ghost" size="sm">
                          Edit
                        </Button>
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </div>
  );
}
