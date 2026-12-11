import { Link } from 'react-router-dom';
import { Minus, Plus, ShoppingBag, Trash2, X } from 'lucide-react';
import { useCartStore } from '@/stores/cartStore';
import { formatPKR } from '@/utils/format';

export function CartDrawer() {
  const { items, drawerOpen, setDrawerOpen, updateQuantity, removeItem, subtotal } = useCartStore();

  if (!drawerOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-black/40 backdrop-blur-[1px]">
      <div className="flex h-full w-full max-w-md flex-col bg-[var(--bg-surface)] shadow-2xl">
        <div className="flex items-center justify-between border-b border-[var(--border-soft)] px-6 py-4">
          <div className="flex items-center gap-2">
            <ShoppingBag className="h-4 w-4 text-[var(--emerald)]" />
            <h2 className="font-serif text-xl font-semibold">Your Bag</h2>
          </div>
          <button
            type="button"
            onClick={() => setDrawerOpen(false)}
            aria-label="Close cart"
            className="rounded-lg p-1.5 text-[var(--text-muted)] hover:bg-[var(--bg-sand)] cursor-pointer"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="flex-1 overflow-y-auto px-6 py-4">
          {items.length === 0 ? (
            <div className="flex h-full flex-col items-center justify-center text-center">
              <ShoppingBag className="h-10 w-10 text-[var(--text-muted)]" />
              <p className="mt-3 font-serif text-lg font-medium">Your bag is empty</p>
              <p className="mt-1 text-xs text-[var(--text-muted)]">Explore our latest lawn, chiffon, and silk collections.</p>
              <Link
                to="/shop"
                onClick={() => setDrawerOpen(false)}
                className="mt-5 rounded-full bg-[var(--emerald)] px-6 py-2.5 text-xs font-medium text-white hover:bg-[var(--emerald-hover)]"
              >
                Continue Shopping
              </Link>
            </div>
          ) : (
            <ul className="divide-y divide-[var(--border-soft)]">
              {items.map((item) => (
                <li key={item.variantSizeId} className="flex gap-4 py-4">
                  <div
                    className="h-20 w-16 shrink-0 rounded-lg border border-[var(--border-soft)] bg-[var(--bg-sand)] bg-cover bg-center"
                    style={item.imageUrl ? { backgroundImage: `url(${item.imageUrl})` } : { backgroundColor: item.colorHex }}
                  />
                  <div className="flex flex-1 flex-col justify-between">
                    <div className="flex justify-between gap-2">
                      <div>
                        <Link
                          to={`/product/${item.productSlug}`}
                          onClick={() => setDrawerOpen(false)}
                          className="text-sm font-medium hover:underline"
                        >
                          {item.productName}
                        </Link>
                        <p className="mt-0.5 text-xs text-[var(--text-muted)]">
                          {item.colorName} • Size {item.size}
                        </p>
                      </div>
                      <button
                        type="button"
                        onClick={() => removeItem(item.variantSizeId)}
                        aria-label={`Remove ${item.productName}`}
                        className="text-[var(--text-muted)] hover:text-red-600 cursor-pointer"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </div>
                    <div className="mt-2 flex items-center justify-between">
                      <div className="inline-flex items-center rounded-full border border-[var(--border-soft)]">
                        <button
                          type="button"
                          onClick={() => updateQuantity(item.variantSizeId, item.quantity - 1)}
                          aria-label="Decrease quantity"
                          className="px-2.5 py-1 text-xs cursor-pointer"
                        >
                          <Minus className="h-3 w-3" />
                        </button>
                        <span className="px-2 text-xs font-medium">{item.quantity}</span>
                        <button
                          type="button"
                          onClick={() => updateQuantity(item.variantSizeId, item.quantity + 1)}
                          aria-label="Increase quantity"
                          className="px-2.5 py-1 text-xs cursor-pointer"
                        >
                          <Plus className="h-3 w-3" />
                        </button>
                      </div>
                      <span className="text-xs font-semibold">{formatPKR(item.unitPrice * item.quantity)}</span>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>

        {items.length > 0 && (
          <div className="border-t border-[var(--border-soft)] bg-[var(--bg-ivory)] p-6 space-y-3">
            <div className="flex justify-between text-sm">
              <span className="text-[var(--text-muted)]">Subtotal</span>
              <span className="font-semibold">{formatPKR(subtotal())}</span>
            </div>
            <p className="text-[11px] text-[var(--text-muted)]">Cash on Delivery available nationwide across Pakistan.</p>
            <div className="grid grid-cols-2 gap-3 pt-1">
              <Link
                to="/cart"
                onClick={() => setDrawerOpen(false)}
                className="rounded-full border border-[var(--border-soft)] bg-[var(--bg-surface)] py-2.5 text-center text-xs font-medium hover:bg-[var(--bg-sand)]"
              >
                View Bag
              </Link>
              <Link
                to="/checkout"
                onClick={() => setDrawerOpen(false)}
                className="rounded-full bg-[var(--emerald)] py-2.5 text-center text-xs font-medium text-white hover:bg-[var(--emerald-hover)]"
              >
                Checkout
              </Link>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
