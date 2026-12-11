import { Link } from 'react-router-dom';
import { Minus, Plus, Trash2 } from 'lucide-react';
import { useCartStore } from '@/stores/cartStore';
import { formatPKR } from '@/utils/format';

export function CartPage() {
  const { items, updateQuantity, removeItem, subtotal } = useCartStore();

  return (
    <div className="mx-auto max-w-5xl px-4 py-12 sm:px-6 lg:px-8">
      <h1 className="font-serif text-3xl font-semibold">Shopping Bag</h1>
      {items.length === 0 ? (
        <div className="mt-8 rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-surface)] p-12 text-center">
          <p className="font-serif text-xl">Your shopping bag is empty.</p>
          <Link
            to="/shop"
            className="mt-5 inline-block rounded-full bg-[var(--emerald)] px-7 py-2.5 text-xs font-semibold uppercase tracking-wider text-white"
          >
            Continue Shopping
          </Link>
        </div>
      ) : (
        <div className="mt-8 grid grid-cols-1 gap-8 lg:grid-cols-3">
          <div className="lg:col-span-2 divide-y divide-[var(--border-soft)] rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-surface)]">
            {items.map((item) => (
              <div key={item.variantSizeId} className="flex items-center justify-between gap-4 p-5">
                <div>
                  <Link to={`/product/${item.productSlug}`} className="font-serif text-lg font-semibold hover:underline">
                    {item.productName}
                  </Link>
                  <p className="text-xs text-[var(--text-muted)]">
                    {item.colorName} • Size {item.size} • <span className="font-mono">{item.sku}</span>
                  </p>
                  <p className="mt-1 text-xs font-semibold">{formatPKR(item.unitPrice)}</p>
                </div>
                <div className="flex items-center gap-4">
                  <div className="inline-flex items-center rounded-full border border-[var(--border-soft)]">
                    <button type="button" onClick={() => updateQuantity(item.variantSizeId, item.quantity - 1)} className="px-2.5 py-1 cursor-pointer">
                      <Minus className="h-3 w-3" />
                    </button>
                    <span className="px-2 text-xs font-medium">{item.quantity}</span>
                    <button type="button" onClick={() => updateQuantity(item.variantSizeId, item.quantity + 1)} className="px-2.5 py-1 cursor-pointer">
                      <Plus className="h-3 w-3" />
                    </button>
                  </div>
                  <button type="button" onClick={() => removeItem(item.variantSizeId)} className="text-[var(--text-muted)] hover:text-red-600 cursor-pointer">
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              </div>
            ))}
          </div>

          <div className="h-fit rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-surface)] p-6 space-y-4">
            <h2 className="font-serif text-xl font-semibold">Order Summary</h2>
            <div className="flex justify-between text-sm">
              <span className="text-[var(--text-muted)]">Subtotal</span>
              <span className="font-semibold">{formatPKR(subtotal())}</span>
            </div>
            <Link
              to="/checkout"
              className="block w-full rounded-full bg-[var(--emerald)] py-3 text-center text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--emerald-hover)]"
            >
              Proceed to Checkout
            </Link>
          </div>
        </div>
      )}
    </div>
  );
}
