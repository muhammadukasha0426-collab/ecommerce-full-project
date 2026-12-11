import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { CartItem } from '@/types/store';

interface CartState {
  items: CartItem[];
  drawerOpen: boolean;
  setDrawerOpen: (open: boolean) => void;
  addItem: (item: CartItem) => void;
  updateQuantity: (variantSizeId: number, quantity: number) => void;
  removeItem: (variantSizeId: number) => void;
  clearCart: () => void;
  subtotal: () => number;
  totalCount: () => number;
}

export const useCartStore = create<CartState>()(
  persist(
    (set, get) => ({
      items: [],
      drawerOpen: false,
      setDrawerOpen: (drawerOpen) => set({ drawerOpen }),
      addItem: (item) => {
        set((state) => {
          const existing = state.items.find((i) => i.variantSizeId === item.variantSizeId);
          if (existing) {
            const nextQty = Math.min(existing.quantity + item.quantity, item.maxStock);
            return {
              drawerOpen: true,
              items: state.items.map((i) =>
                i.variantSizeId === item.variantSizeId ? { ...i, quantity: nextQty } : i,
              ),
            };
          }
          return { drawerOpen: true, items: [...state.items, item] };
        });
      },
      updateQuantity: (variantSizeId, quantity) => {
        if (quantity <= 0) {
          get().removeItem(variantSizeId);
          return;
        }
        set((state) => ({
          items: state.items.map((i) =>
            i.variantSizeId === variantSizeId ? { ...i, quantity: Math.min(quantity, i.maxStock) } : i,
          ),
        }));
      },
      removeItem: (variantSizeId) =>
        set((state) => ({ items: state.items.filter((i) => i.variantSizeId !== variantSizeId) })),
      clearCart: () => set({ items: [] }),
      subtotal: () => get().items.reduce((sum, i) => sum + i.unitPrice * i.quantity, 0),
      totalCount: () => get().items.reduce((sum, i) => sum + i.quantity, 0),
    }),
    {
      name: 'mehraab-store-cart',
      partialize: (state) => ({ items: state.items }),
    },
  ),
);
