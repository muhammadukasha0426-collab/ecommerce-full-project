import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { adminService } from '@/services/admin/adminService';
import {
  Area,
  AreaChart,
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { AlertTriangle, Clock, DollarSign, ShoppingBag, TrendingUp, Users } from 'lucide-react';
import { Card, CardHeader } from '@/components/ui/Card';
import { PageHeader } from '@/components/ui/PageHeader';
import { Badge } from '@/components/ui/Badge';
import { PreviewBanner } from '@/components/feedback/PreviewBanner';
import { formatPKR } from '@/utils/format';

type DateRange = 'today' | '7d' | '30d' | '90d';

const PREVIEW_REVENUE = [
  { day: 'Mon', revenue: 145000, orders: 12 },
  { day: 'Tue', revenue: 198000, orders: 16 },
  { day: 'Wed', revenue: 162000, orders: 14 },
  { day: 'Thu', revenue: 245000, orders: 21 },
  { day: 'Fri', revenue: 312000, orders: 27 },
  { day: 'Sat', revenue: 389000, orders: 33 },
  { day: 'Sun', revenue: 294000, orders: 24 },
];

const PREVIEW_STATUS = [
  { name: 'Delivered', value: 64, color: '#10b981' },
  { name: 'Processing', value: 18, color: '#b8954f' },
  { name: 'Shipped', value: 12, color: '#6366f1' },
  { name: 'Pending', value: 6, color: '#f59e0b' },
];

const PREVIEW_TOP_PRODUCTS = [
  { name: 'Zari Embroidered Lawn Suit', sku: 'MHB-ZEL-EMR-M', sold: 48, revenue: 600000 },
  { name: 'Noor Chiffon Formal', sku: 'MHB-NCF-IVR-L', sold: 32, revenue: 720000 },
  { name: 'Meher Silk Pret', sku: 'MHB-MSP-OBS-S', sold: 29, revenue: 435000 },
];

export function DashboardPage() {
  const [range, setRange] = useState<DateRange>('7d');
  const summaryQuery = useQuery({
    queryKey: ['admin-dashboard-summary'],
    queryFn: () => adminService.getDashboardSummary(),
  });
  const s = summaryQuery.data;

  const kpis = [
    { label: 'Total Revenue', value: formatPKR(s?.totalRevenue ?? 0), icon: DollarSign, note: 'Live' },
    { label: 'Total Orders', value: String(s?.totalOrders ?? 0), icon: ShoppingBag, note: 'Live' },
    { label: 'Total Customers', value: String(s?.totalCustomers ?? 0), icon: Users, note: 'Live' },
    { label: 'Total Products', value: String(s?.totalProducts ?? 0), icon: TrendingUp, note: 'Live' },
    { label: 'Pending Orders', value: String(s?.pendingOrders ?? 0), icon: Clock, note: 'Live' },
    { label: 'Low Stock SKUs', value: String(s?.lowStockCount ?? 0), icon: AlertTriangle, note: 'Live' },
  ];

  return (
    <div>
      <PageHeader
        title="Executive Overview"
        description="Storefront performance, order velocity, and inventory health."
        actions={
          <div className="inline-flex rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-surface)] p-0.5">
            {(['today', '7d', '30d', '90d'] as DateRange[]).map((r) => (
              <button
                key={r}
                type="button"
                onClick={() => setRange(r)}
                className={`rounded-md px-3 py-1.5 text-xs font-medium transition-colors cursor-pointer ${
                  range === r
                    ? 'bg-[var(--text-primary)] text-[var(--bg-canvas)]'
                    : 'text-[var(--text-secondary)] hover:text-[var(--text-primary)]'
                }`}
              >
                {r === 'today' ? 'Today' : r.toUpperCase()}
              </button>
            ))}
          </div>
        }
      />

      <PreviewBanner endpointNote="Showing development preview metrics. Live analytics will connect to GET /api/v1/admin/dashboard/summary and /sales in Command 04/06." />

      {/* KPI Grid */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6">
        {kpis.map((kpi) => {
          const Icon = kpi.icon;
          return (
            <Card key={kpi.label} className="p-4">
              <div className="flex items-center justify-between">
                <span className="text-xs font-medium text-[var(--text-muted)]">{kpi.label}</span>
                <Icon className="h-4 w-4 text-[var(--accent-gold)]" />
              </div>
              <p className="mt-2 font-serif text-2xl font-semibold text-[var(--text-primary)]">{kpi.value}</p>
              <div className="mt-2">
                <Badge tone="gold">{kpi.note}</Badge>
              </div>
            </Card>
          );
        })}
      </div>

      {/* Charts */}
      <div className="mt-6 grid grid-cols-1 gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <CardHeader title="Revenue Over Time (PKR)" description="Daily gross merchandise value" />
          <div className="h-72 p-4">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={PREVIEW_REVENUE}>
                <defs>
                  <linearGradient id="goldFill" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#b8954f" stopOpacity={0.35} />
                    <stop offset="95%" stopColor="#b8954f" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--border-subtle)" />
                <XAxis dataKey="day" stroke="var(--text-muted)" fontSize={12} />
                <YAxis stroke="var(--text-muted)" fontSize={12} />
                <Tooltip />
                <Area type="monotone" dataKey="revenue" stroke="#b8954f" strokeWidth={2} fill="url(#goldFill)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </Card>

        <Card>
          <CardHeader title="Order Status Distribution" description="Current fulfilment mix" />
          <div className="h-72 p-4">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={PREVIEW_STATUS} dataKey="value" nameKey="name" innerRadius={55} outerRadius={85} paddingAngle={3}>
                  {PREVIEW_STATUS.map((entry) => (
                    <Cell key={entry.name} fill={entry.color} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </Card>
      </div>

      {/* Orders bar + Top products */}
      <div className="mt-6 grid grid-cols-1 gap-6 lg:grid-cols-2">
        <Card>
          <CardHeader title="Orders Over Time" description="Daily order volume" />
          <div className="h-64 p-4">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={PREVIEW_REVENUE}>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--border-subtle)" />
                <XAxis dataKey="day" stroke="var(--text-muted)" fontSize={12} />
                <YAxis stroke="var(--text-muted)" fontSize={12} />
                <Tooltip />
                <Bar dataKey="orders" fill="#b8954f" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>

        <Card>
          <CardHeader title="Best-Selling Products" description="Top performers by revenue (Preview)" />
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-[var(--border-subtle)] text-[var(--text-muted)]">
                <tr>
                  <th className="px-5 py-3 font-medium">Product</th>
                  <th className="px-5 py-3 font-medium">SKU</th>
                  <th className="px-5 py-3 font-medium text-right">Units</th>
                  <th className="px-5 py-3 font-medium text-right">Revenue</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[var(--border-subtle)]">
                {PREVIEW_TOP_PRODUCTS.map((p) => (
                  <tr key={p.sku} className="hover:bg-[var(--bg-subtle)]/60">
                    <td className="px-5 py-3 font-medium text-[var(--text-primary)]">{p.name}</td>
                    <td className="px-5 py-3 font-mono text-[var(--text-muted)]">{p.sku}</td>
                    <td className="px-5 py-3 text-right">{p.sold}</td>
                    <td className="px-5 py-3 text-right font-medium">{formatPKR(p.revenue)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      </div>
    </div>
  );
}
