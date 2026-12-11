# Admin Dashboard — Design & Architecture

App: `admin-dashboard/` — React 18 + Vite + TypeScript + Tailwind CSS. Dev port 5173. Independent design system (does **not** share tokens/components with the storefront).

## 1. Dependencies (planned)
`react-router-dom` (v6), `@tanstack/react-query`, `@tanstack/react-table`, `zustand`, `recharts`, `framer-motion`, `lucide-react`, `react-hook-form` + `zod` + `@hookform/resolvers`, `axios`, `clsx` + `tailwind-merge` + `class-variance-authority`, `date-fns`, `sonner` (toasts), `@dnd-kit/core` (media reorder). Component primitives: Radix UI (headless, free) wrapped in own `ui/` components. Vitest + Testing Library.

## 2. Visual design system — "Noir Atelier"
- **Palette (CSS variables, light/dark):** ink `#0A0A0A`, graphite `#171717`, charcoal `#262626`, stone neutrals 50–900, ivory surface `#FAFAF9`, hairline border `#E7E5E4` (dark `#2A2A2A`), single restrained accent **champagne gold `#B8975A`** for highlights/active states; semantic: success `#15803D`, warning `#B45309`, danger `#B91C1C`, info `#1D4ED8` (soft tinted backgrounds only).
- **Typography:** Inter (UI, tabular numbers for data) + "Fraunces"/"Playfair Display" only for large page titles & KPI numbers sparingly. Scale 12/13/14/16/20/24/32.
- **Shape/elevation:** radius 10px cards, 8px controls; 1px hairlines first, shadows subtle (`0 1px 2px rgb(0 0 0/.04), 0 8px 24px -12px rgb(0 0 0/.12)`).
- **Spacing:** 4px grid; page gutter 24/32px; max content width 1440.
- **Motion:** Framer Motion; 150–250ms ease-out; page fade/slide 8px, list stagger, sidebar width spring; respects `prefers-reduced-motion`.
- **Icons:** Lucide, 1.75 stroke, 16/18/20px.
- **Theme:** `class` dark mode, persisted in Zustand (`ui-store`), defaults to system.
- **Charts (Recharts):** monochrome ink series + gold highlight; soft gridlines; custom tooltip.
- **Tables:** sticky header, row hover, density toggle, column visibility, sortable, server-side pagination/filter, bulk actions, row skeletons.

## 3. Layout & global features
Collapsible sidebar (grouped nav, permission-filtered, tooltip when collapsed, persisted), top header (breadcrumbs, ⌘K global command/search palette hitting `/admin/search`, notifications popover with unread badge, theme toggle, profile menu), mobile drawer nav, responsive down to 360px (tables → card lists).

## 4. Navigation / pages
| Group | Routes |
|---|---|
| Overview | `/` Dashboard |
| Catalog | `/products`, `/products/new`, `/products/:id` (tabbed form), `/categories`, `/collections` (curated + SEO fields), `/brands`, `/attributes` (colors & sizes), `/media-library` |
| Inventory | `/inventory` (warehouse filter), `/inventory/movements`, `/warehouses` (list shown only when >1 warehouse) |
| Sales | `/orders`, `/orders/:id`, `/returns`, `/refunds`, `/shipments` |
| Customers | `/customers`, `/customers/:id`, `/reviews` |
| Marketing | `/coupons`, `/promotions`, `/banners` |
| Insights | `/reports/(sales|revenue|products|inventory|customers|returns)` |
| Settings | `/settings/store`, `/settings/shipping`, `/settings/payments`, `/staff`, `/roles`, `/audit-log` |
| Auth | `/login`, `/forgot-password`, `/reset-password` |

**Dashboard widgets:** KPI cards (revenue, orders, AOV, new customers with deltas + sparkline), revenue/sales area chart with range selector, orders-by-status donut, top products bar, category performance, recent orders table, low-stock list, pending returns/reviews counters.

**Product form (tabs):** General (name, slug, category, brand, descriptions, specs, fabric/care, SEO) · Variants & Sizes (color rows: color picker+HEX, SKU grid by size, price adj., stock, availability) · Media (per-color image uploader with drag reorder, primary, video upload) · 3D & Textures (per-color GLB upload, texture slots by role/mesh, material JSON editor with live preview using a lightweight `<model-viewer>`-free R3F preview *or* simple validation summary in later commands) · Pricing & Inventory · Related products · Publishing (draft/publish/featured, preview link).

## 5. Folder architecture (`admin-dashboard/src`)
```
src/
├── app/            router.tsx, providers.tsx (Query, Theme, Toaster), guards (RequireAuth, RequirePermission)
├── assets/
├── components/
│   ├── ui/         Button, Input, Select, Dialog, Drawer, Tabs, Badge, Card, Skeleton, EmptyState, ErrorState, Toast, DataTable, ConfirmDialog, FormField …
│   ├── layout/     Sidebar, Header, Breadcrumbs, PageHeader, CommandPalette, NotificationsPopover, UserMenu
│   └── charts/     RevenueChart, StatusDonut, TopProductsBar, Sparkline, ChartCard
├── features/       one folder per domain: auth, dashboard, products (components/, hooks/, api.ts, schemas.ts, types.ts), variants, media, models3d, categories, brands, attributes, inventory, orders, returns, customers, coupons, promotions, banners, reviews, shipping, payments, reports, staff, settings, audit
├── pages/          thin route components composing features
├── lib/            apiClient.ts (axios + refresh interceptor), queryClient.ts, format.ts, permissions.ts, cn.ts
├── store/          auth-store.ts, ui-store.ts (sidebar, theme, density)
├── hooks/          useDebounce, usePagination, usePermission, useDisclosure
├── types/          api.ts (envelope, PageResponse, ApiError)
├── styles/         index.css (tokens as CSS vars), tailwind layers
└── main.tsx
```
Conventions: server state → TanStack Query only; Zustand only for auth session, UI prefs; forms via RHF+zod; query keys `[feature, ...]` factories; no business logic in pages.

## 6. UX state standard (every page)
`Loading` (skeletons matching layout) · `Empty` (illustration/icon, explanation, primary CTA) · `Error` (message, requestId, Retry) · `Success` (toast + optimistic updates where safe) · destructive actions via confirm dialog · unsaved-changes guard on forms · 403 page · 404 page.

## 7. Security & quality
Access token in memory only; refresh via httpOnly cookie; route guards by permission; hide, never rely on hiding (backend enforces). No secrets in bundle (`VITE_*` only public values). Accessibility: focus rings, keyboard nav, ARIA labels, contrast ≥ 4.5:1. Code-split routes with `React.lazy`; Recharts loaded lazily.
