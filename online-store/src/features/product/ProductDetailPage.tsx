import { lazy, Suspense, useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Box, Check, Minus, Plus, Ruler, ShieldCheck, Truck } from 'lucide-react';
import { useCartStore } from '@/stores/cartStore';
import { useRecentlyViewedStore } from '@/stores/recentlyViewedStore';
import { formatPKR } from '@/utils/format';
import type { StoreProduct } from '@/types/store';

const Product3DViewer = lazy(() =>
  import('@/components/three/Product3DViewer').then((m) => ({ default: m.Product3DViewer })),
);

const SAMPLE_PRODUCT: StoreProduct = {
  id: 12,
  slug: 'zari-embroidered-lawn-suit',
  name: 'Zari Embroidered Lawn Suit',
  description:
    'Three-piece pure Swiss lawn ensemble featuring intricate tilla embroidery on the neckline and a digitally printed chiffon dupatta.',
  category: { id: 3, name: 'Lawn', slug: 'lawn' },
  brand: { id: 1, name: 'MEHRAAB' },
  basePrice: 12500,
  compareAtPrice: 15000,
  currency: 'PKR',
  has3d: false,
  variants: [
    {
      id: 101,
      colorName: 'Emerald',
      hex: '#0B6B4F',
      available: true,
      price: 12500,
      images: [],
      model3d: null,
      sizes: [
        { variantSizeId: 1001, size: 'S', sku: 'MHB-ZEL-EMR-S', price: 12500, stock: 5, inStock: true },
        { variantSizeId: 1002, size: 'M', sku: 'MHB-ZEL-EMR-M', price: 12500, stock: 7, inStock: true },
        { variantSizeId: 1003, size: 'L', sku: 'MHB-ZEL-EMR-L', price: 12500, stock: 0, inStock: false },
      ],
    },
    {
      id: 102,
      colorName: 'Ivory',
      hex: '#F3EFE6',
      available: true,
      price: 13000,
      images: [],
      model3d: null,
      sizes: [
        { variantSizeId: 1004, size: 'S', sku: 'MHB-ZEL-IVR-S', price: 13000, stock: 4, inStock: true },
        { variantSizeId: 1005, size: 'M', sku: 'MHB-ZEL-IVR-M', price: 13000, stock: 6, inStock: true },
      ],
    },
  ],
};

export function ProductDetailPage() {
  const { slug } = useParams();
  const navigate = useNavigate();
  const addItem = useCartStore((s) => s.addItem);
  const recordView = useRecentlyViewedStore((s) => s.recordView);

  const product = SAMPLE_PRODUCT;
  const [selectedVariantId, setSelectedVariantId] = useState(product.variants[0].id);
  const activeVariant = product.variants.find((v) => v.id === selectedVariantId) ?? product.variants[0];
  const [selectedSizeId, setSelectedSizeId] = useState(activeVariant.sizes[0].variantSizeId);
  const activeSize = activeVariant.sizes.find((s) => s.variantSizeId === selectedSizeId) ?? activeVariant.sizes[0];
  const [quantity, setQuantity] = useState(1);
  const [viewMode, setViewMode] = useState<'2D' | '3D'>('2D');

  useEffect(() => {
    if (slug) recordView(slug);
  }, [slug, recordView]);

  const handleVariantChange = (variantId: number) => {
    setSelectedVariantId(variantId);
    const next = product.variants.find((v) => v.id === variantId);
    if (next && next.sizes.length > 0) {
      setSelectedSizeId(next.sizes[0].variantSizeId);
    }
    setQuantity(1);
  };

  const handleAddToCart = (goToCheckout = false) => {
    if (!activeSize.inStock) return;
    addItem({
      variantSizeId: activeSize.variantSizeId,
      productId: product.id,
      productSlug: slug || product.slug,
      productName: product.name,
      colorName: activeVariant.colorName,
      colorHex: activeVariant.hex,
      size: activeSize.size,
      sku: activeSize.sku,
      imageUrl: activeVariant.images[0]?.url || '',
      unitPrice: activeSize.price,
      quantity,
      maxStock: activeSize.stock,
    });
    if (goToCheckout) navigate('/checkout');
  };

  const fallback2D = (
    <div
      className="flex aspect-[3/4] w-full flex-col items-center justify-center rounded-2xl border border-[var(--border-soft)] p-8 text-center transition-colors"
      style={{ backgroundColor: activeVariant.hex }}
    >
      <span className="rounded-full bg-white/90 px-4 py-1.5 text-xs font-medium text-[var(--text-ink)]">
        {activeVariant.colorName} • 2D Gallery View
      </span>
    </div>
  );

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="grid grid-cols-1 gap-10 lg:grid-cols-2">
        {/* Left: 2D / 3D Viewer */}
        <div>
          <div className="mb-3 flex items-center justify-between">
            <span className="text-xs uppercase tracking-wider text-[var(--text-muted)]">
              {product.category?.name}
            </span>
            <div className="inline-flex rounded-full border border-[var(--border-soft)] bg-[var(--bg-surface)] p-0.5">
              <button
                type="button"
                onClick={() => setViewMode('2D')}
                className={`rounded-full px-3.5 py-1 text-xs font-medium cursor-pointer ${
                  viewMode === '2D' ? 'bg-[var(--text-ink)] text-white' : 'text-[var(--text-muted)]'
                }`}
              >
                2D Gallery
              </button>
              <button
                type="button"
                onClick={() => setViewMode('3D')}
                className={`inline-flex items-center gap-1 rounded-full px-3.5 py-1 text-xs font-medium cursor-pointer ${
                  viewMode === '3D' ? 'bg-[var(--emerald)] text-white' : 'text-[var(--text-muted)]'
                }`}
              >
                <Box className="h-3 w-3" /> 3D View
              </button>
            </div>
          </div>

          {viewMode === '3D' ? (
            <Suspense fallback={fallback2D}>
              <Product3DViewer
                glbUrl={activeVariant.model3d?.glbUrl}
                scale={activeVariant.model3d?.scale}
                productName={product.name}
                fallback2D={fallback2D}
              />
            </Suspense>
          ) : (
            fallback2D
          )}
        </div>

        {/* Right: Purchase Controls */}
        <div className="space-y-6">
          <div>
            <h1 className="font-serif text-3xl font-semibold sm:text-4xl">{product.name}</h1>
            <div className="mt-3 flex items-baseline gap-3">
              <span className="text-xl font-semibold text-[var(--emerald)]">{formatPKR(activeSize.price)}</span>
              {product.compareAtPrice && (
                <span className="text-sm text-[var(--text-muted)] line-through">
                  {formatPKR(product.compareAtPrice)}
                </span>
              )}
            </div>
            <p className="mt-3 text-sm leading-relaxed text-[var(--text-muted)]">{product.description}</p>
          </div>

          {/* Color */}
          <div>
            <p className="text-xs font-semibold uppercase tracking-wider">
              Color: <span className="font-normal text-[var(--text-muted)]">{activeVariant.colorName}</span>
            </p>
            <div className="mt-2.5 flex gap-3">
              {product.variants.map((v) => (
                <button
                  key={v.id}
                  type="button"
                  onClick={() => handleVariantChange(v.id)}
                  aria-label={`Select color ${v.colorName}`}
                  className={`flex h-9 w-9 items-center justify-center rounded-full border-2 cursor-pointer ${
                    v.id === activeVariant.id ? 'border-[var(--emerald)]' : 'border-[var(--border-soft)]'
                  }`}
                  style={{ backgroundColor: v.hex }}
                >
                  {v.id === activeVariant.id && <Check className="h-4 w-4 text-white drop-shadow" />}
                </button>
              ))}
            </div>
          </div>

          {/* Size */}
          <div>
            <div className="flex items-center justify-between">
              <p className="text-xs font-semibold uppercase tracking-wider">Size</p>
              <span className="inline-flex items-center gap-1 text-xs text-[var(--text-muted)]">
                <Ruler className="h-3.5 w-3.5" /> Standard PK Sizing
              </span>
            </div>
            <div className="mt-2.5 flex flex-wrap gap-2">
              {activeVariant.sizes.map((s) => (
                <button
                  key={s.variantSizeId}
                  type="button"
                  disabled={!s.inStock}
                  onClick={() => {
                    setSelectedSizeId(s.variantSizeId);
                    setQuantity(1);
                  }}
                  className={`rounded-lg border px-4 py-2 text-xs font-medium cursor-pointer disabled:opacity-40 disabled:cursor-not-allowed ${
                    s.variantSizeId === activeSize.variantSizeId
                      ? 'border-[var(--emerald)] bg-[var(--emerald)] text-white'
                      : 'border-[var(--border-soft)] bg-[var(--bg-surface)]'
                  }`}
                >
                  {s.size} {!s.inStock && '(Out)'}
                </button>
              ))}
            </div>
            <p className="mt-2 font-mono text-[11px] text-[var(--text-muted)]">
              SKU: {activeSize.sku} • {activeSize.inStock ? `${activeSize.stock} available` : 'Out of stock'}
            </p>
          </div>

          {/* Quantity & Actions */}
          <div className="flex flex-wrap items-center gap-3 pt-2">
            <div className="inline-flex items-center rounded-full border border-[var(--border-soft)] bg-[var(--bg-surface)]">
              <button
                type="button"
                onClick={() => setQuantity((q) => Math.max(1, q - 1))}
                aria-label="Decrease quantity"
                className="px-3.5 py-2.5 cursor-pointer"
              >
                <Minus className="h-3.5 w-3.5" />
              </button>
              <span className="px-3 text-xs font-semibold">{quantity}</span>
              <button
                type="button"
                onClick={() => setQuantity((q) => Math.min(activeSize.stock, q + 1))}
                aria-label="Increase quantity"
                className="px-3.5 py-2.5 cursor-pointer"
              >
                <Plus className="h-3.5 w-3.5" />
              </button>
            </div>

            <button
              type="button"
              disabled={!activeSize.inStock}
              onClick={() => handleAddToCart(false)}
              className="flex-1 rounded-full bg-[var(--emerald)] px-6 py-3 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--emerald-hover)] disabled:opacity-40 cursor-pointer"
            >
              Add to Bag
            </button>

            <button
              type="button"
              disabled={!activeSize.inStock}
              onClick={() => handleAddToCart(true)}
              className="rounded-full border border-[var(--text-ink)] px-6 py-3 text-xs font-semibold uppercase tracking-wider hover:bg-[var(--text-ink)] hover:text-white disabled:opacity-40 cursor-pointer"
            >
              Buy Now
            </button>
          </div>

          <div className="grid grid-cols-1 gap-3 border-t border-[var(--border-soft)] pt-5 text-xs text-[var(--text-muted)] sm:grid-cols-2">
            <div className="flex items-center gap-2">
              <Truck className="h-4 w-4 text-[var(--emerald)]" />
              Cash on Delivery across Pakistan
            </div>
            <div className="flex items-center gap-2">
              <ShieldCheck className="h-4 w-4 text-[var(--emerald)]" />
              100% Authentic MEHRAAB Craft
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
