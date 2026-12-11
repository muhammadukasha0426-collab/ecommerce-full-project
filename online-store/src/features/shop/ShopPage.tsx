import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Box, Search, SlidersHorizontal, X } from 'lucide-react';
import { formatPKR } from '@/utils/format';

export interface PreviewCatalogItem {
  slug: string;
  name: string;
  category: string;
  basePrice: number;
  compareAtPrice: number | null;
  has3d: boolean;
  isNewArrival: boolean;
  colorHex: string;
  colorName: string;
}

const PREVIEW_CATALOG: PreviewCatalogItem[] = [
  {
    slug: 'zari-embroidered-lawn-suit',
    name: 'Zari Embroidered Lawn Suit',
    category: 'Lawn',
    basePrice: 12500,
    compareAtPrice: 15000,
    has3d: true,
    isNewArrival: true,
    colorHex: '#0B6B4F',
    colorName: 'Emerald',
  },
  {
    slug: 'noor-chiffon-formal',
    name: 'Noor Chiffon Formal',
    category: 'Chiffon',
    basePrice: 22500,
    compareAtPrice: null,
    has3d: true,
    isNewArrival: true,
    colorHex: '#F3EFE6',
    colorName: 'Ivory',
  },
  {
    slug: 'meher-silk-pret',
    name: 'Meher Silk Pret',
    category: 'Silk',
    basePrice: 15000,
    compareAtPrice: 17500,
    has3d: false,
    isNewArrival: false,
    colorHex: '#18181B',
    colorName: 'Obsidian',
  },
];

export function ShopPage() {
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('ALL');
  const [sort, setSort] = useState<'newest' | 'price_asc' | 'price_desc'>('newest');
  const [mobileFiltersOpen, setMobileFiltersOpen] = useState(false);

  const filtered = PREVIEW_CATALOG.filter((p) => {
    const matchSearch = !search.trim() || p.name.toLowerCase().includes(search.toLowerCase());
    const matchCat = category === 'ALL' || p.category === category;
    return matchSearch && matchCat;
  }).sort((a, b) => {
    if (sort === 'price_asc') return a.basePrice - b.basePrice;
    if (sort === 'price_desc') return b.basePrice - a.basePrice;
    return 0;
  });

  const filterControls = (
    <div className="space-y-6">
      <div>
        <h3 className="text-xs font-semibold uppercase tracking-wider">Category</h3>
        <div className="mt-3 flex flex-col gap-2">
          {['ALL', 'Lawn', 'Chiffon', 'Silk'].map((cat) => (
            <button
              key={cat}
              type="button"
              onClick={() => setCategory(cat)}
              className={`text-left text-xs cursor-pointer ${
                category === cat ? 'font-semibold text-[var(--emerald)]' : 'text-[var(--text-muted)]'
              }`}
            >
              {cat === 'ALL' ? 'All Collections' : cat}
            </button>
          ))}
        </div>
      </div>
    </div>
  );

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="border-b border-[var(--border-soft)] pb-6">
        <h1 className="font-serif text-3xl font-semibold sm:text-4xl">The Collection</h1>
        <p className="mt-1 text-xs text-[var(--text-muted)]">
          Public storefront catalog endpoints (GET /api/v1/store/products) are pending; showing editorial preview.
        </p>
      </div>

      <div className="mt-6 flex flex-wrap items-center justify-between gap-3">
        <div className="relative w-full sm:w-72">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[var(--text-muted)]" />
          <input
            type="search"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search couture..."
            className="w-full rounded-full border border-[var(--border-soft)] bg-[var(--bg-surface)] py-2 pl-9 pr-4 text-xs focus:border-[var(--emerald)] focus:outline-none"
          />
        </div>

        <div className="flex items-center gap-2">
          <button
            type="button"
            onClick={() => setMobileFiltersOpen(true)}
            className="inline-flex items-center gap-1.5 rounded-full border border-[var(--border-soft)] bg-[var(--bg-surface)] px-4 py-2 text-xs font-medium lg:hidden cursor-pointer"
          >
            <SlidersHorizontal className="h-3.5 w-3.5" /> Filters
          </button>

          <select
            value={sort}
            onChange={(e) => setSort(e.target.value as 'newest' | 'price_asc' | 'price_desc')}
            aria-label="Sort products"
            className="rounded-full border border-[var(--border-soft)] bg-[var(--bg-surface)] px-4 py-2 text-xs"
          >
            <option value="newest">Newest</option>
            <option value="price_asc">Price: Low to High</option>
            <option value="price_desc">Price: High to Low</option>
          </select>
        </div>
      </div>

      <div className="mt-8 grid grid-cols-1 gap-8 lg:grid-cols-4">
        <aside className="hidden lg:block">{filterControls}</aside>

        <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:col-span-3 xl:grid-cols-3">
          {filtered.map((item) => (
            <Link
              key={item.slug}
              to={`/product/${item.slug}`}
              className="group rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-surface)] overflow-hidden transition-shadow hover:shadow-md"
            >
              <div
                className="relative aspect-[3/4] w-full flex items-end p-4"
                style={{ backgroundColor: item.colorHex }}
              >
                <div className="flex gap-1.5">
                  {item.isNewArrival && (
                    <span className="rounded-full bg-white/90 px-2.5 py-0.5 text-[10px] font-semibold uppercase tracking-wider text-[var(--text-ink)]">
                      New
                    </span>
                  )}
                  {item.has3d && (
                    <span className="inline-flex items-center gap-1 rounded-full bg-[var(--emerald)] px-2.5 py-0.5 text-[10px] font-semibold uppercase tracking-wider text-white">
                      <Box className="h-3 w-3" /> 3D
                    </span>
                  )}
                </div>
              </div>
              <div className="p-4">
                <p className="text-[11px] uppercase tracking-wider text-[var(--text-muted)]">{item.category}</p>
                <h2 className="mt-1 font-serif text-lg font-semibold group-hover:text-[var(--emerald)]">{item.name}</h2>
                <div className="mt-2 flex items-center gap-2 text-xs">
                  <span className="font-semibold">{formatPKR(item.basePrice)}</span>
                  {item.compareAtPrice && (
                    <span className="text-[var(--text-muted)] line-through">{formatPKR(item.compareAtPrice)}</span>
                  )}
                </div>
              </div>
            </Link>
          ))}
        </div>
      </div>

      {mobileFiltersOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div className="fixed inset-0 bg-black/40" onClick={() => setMobileFiltersOpen(false)} />
          <div className="relative z-10 w-72 bg-[var(--bg-surface)] p-6">
            <div className="flex items-center justify-between border-b border-[var(--border-soft)] pb-3">
              <span className="font-serif text-lg font-semibold">Filters</span>
              <button type="button" onClick={() => setMobileFiltersOpen(false)} className="cursor-pointer">
                <X className="h-4 w-4" />
              </button>
            </div>
            <div className="mt-4">{filterControls}</div>
          </div>
        </div>
      )}
    </div>
  );
}
