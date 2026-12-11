import { beforeEach, describe, expect, it } from 'vitest';
import { useCartStore } from './cartStore';

describe('cartStore', () => {
  beforeEach(() => {
    useCartStore.getState().clearCart();
  });

  it('adds items and computes PKR subtotal', () => {
    useCartStore.getState().addItem({
      variantSizeId: 1001,
      productId: 12,
      productSlug: 'zari-lawn',
      productName: 'Zari Lawn Suit',
      colorName: 'Emerald',
      colorHex: '#0B6B4F',
      size: 'M',
      sku: 'MHB-ZEL-EMR-M',
      imageUrl: '',
      unitPrice: 12500,
      quantity: 2,
      maxStock: 5,
    });

    expect(useCartStore.getState().totalCount()).toBe(2);
    expect(useCartStore.getState().subtotal()).toBe(25000);
  });
});
