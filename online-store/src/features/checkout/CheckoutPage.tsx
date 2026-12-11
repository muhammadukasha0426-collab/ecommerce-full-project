import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { CheckCircle2 } from 'lucide-react';
import { Link } from 'react-router-dom';
import { storeFetch } from '@/services/api/client';
import { useCartStore } from '@/stores/cartStore';
import { useAuthStore } from '@/stores/authStore';
import { formatPKR } from '@/utils/format';

const checkoutSchema = z.object({
  recipientName: z.string().min(2, 'Full name is required'),
  email: z.string().email('Valid email is required'),
  phone: z.string().regex(/^(\+92|0)?3[0-9]{9}$/, 'Enter a valid Pakistani mobile number'),
  line1: z.string().min(5, 'Street address is required'),
  city: z.string().min(2, 'City is required'),
  province: z.string().min(2, 'Province is required'),
  postalCode: z.string().optional(),
});

type CheckoutValues = z.infer<typeof checkoutSchema>;

interface CheckoutResponse {
  orderNumber: string;
  status: string;
  paymentStatus: string;
  grandTotal: number;
  currency: string;
  trackingToken: string | null;
}

export function CheckoutPage() {
  const { items, subtotal, clearCart } = useCartStore();
  const accessToken = useAuthStore((s) => s.accessToken);
  const [serverError, setServerError] = useState<string | null>(null);
  const [confirmation, setConfirmation] = useState<CheckoutResponse | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<CheckoutValues>({
    resolver: zodResolver(checkoutSchema),
    defaultValues: { province: 'Punjab' },
  });

  const onSubmit = async (values: CheckoutValues) => {
    setServerError(null);
    try {
      const res = await storeFetch<CheckoutResponse>('/store/checkout', {
        method: 'POST',
        token: accessToken,
        body: JSON.stringify({
          items: items.map((i) => ({ variantSizeId: i.variantSizeId, quantity: i.quantity })),
          contact: { email: values.email, phone: values.phone },
          shippingAddress: {
            recipientName: values.recipientName,
            phone: values.phone,
            line1: values.line1,
            city: values.city,
            province: values.province,
            postalCode: values.postalCode || null,
          },
        }),
      });
      setConfirmation(res);
      clearCart();
    } catch (err) {
      setServerError(err instanceof Error ? err.message : 'Could not place order');
    }
  };

  if (confirmation) {
    return (
      <div className="mx-auto max-w-xl px-4 py-16 text-center">
        <CheckCircle2 className="mx-auto h-12 w-12 text-[var(--emerald)]" />
        <h1 className="mt-4 font-serif text-3xl font-semibold">Order Confirmed</h1>
        <p className="mt-2 text-sm text-[var(--text-muted)]">
          Order <span className="font-mono font-semibold text-[var(--text-ink)]">{confirmation.orderNumber}</span>{' '}
          has been placed for {formatPKR(confirmation.grandTotal)} (Cash on Delivery).
        </p>
        <Link
          to="/shop"
          className="mt-6 inline-block rounded-full bg-[var(--emerald)] px-7 py-3 text-xs font-semibold uppercase tracking-wider text-white"
        >
          Continue Shopping
        </Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-5xl px-4 py-12 sm:px-6 lg:px-8">
      <h1 className="font-serif text-3xl font-semibold">Checkout (Cash on Delivery)</h1>

      <div className="mt-8 grid grid-cols-1 gap-8 lg:grid-cols-3">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4 lg:col-span-2 rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-surface)] p-6">
          {serverError && (
            <div role="alert" className="rounded-lg border border-red-500/30 bg-red-50 p-3 text-xs text-red-700">
              {serverError}
            </div>
          )}

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div>
              <label className="block text-xs font-medium">Full Name</label>
              <input {...register('recipientName')} className="mt-1 w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
              {errors.recipientName && <p className="mt-1 text-xs text-red-600">{errors.recipientName.message}</p>}
            </div>
            <div>
              <label className="block text-xs font-medium">Email</label>
              <input type="email" {...register('email')} className="mt-1 w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
              {errors.email && <p className="mt-1 text-xs text-red-600">{errors.email.message}</p>}
            </div>
          </div>

          <div>
            <label className="block text-xs font-medium">Mobile Number (Pakistan)</label>
            <input placeholder="+923001234567" {...register('phone')} className="mt-1 w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
            {errors.phone && <p className="mt-1 text-xs text-red-600">{errors.phone.message}</p>}
          </div>

          <div>
            <label className="block text-xs font-medium">Delivery Address</label>
            <input {...register('line1')} className="mt-1 w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
            {errors.line1 && <p className="mt-1 text-xs text-red-600">{errors.line1.message}</p>}
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <div>
              <label className="block text-xs font-medium">City</label>
              <input {...register('city')} className="mt-1 w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
            </div>
            <div>
              <label className="block text-xs font-medium">Province</label>
              <select {...register('province')} className="mt-1 w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm">
                <option value="Punjab">Punjab</option>
                <option value="Sindh">Sindh</option>
                <option value="KPK">KPK</option>
                <option value="Balochistan">Balochistan</option>
                <option value="ICT">Islamabad</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-medium">Postal Code</label>
              <input {...register('postalCode')} className="mt-1 w-full rounded-lg border border-[var(--border-soft)] px-3 py-2 text-sm" />
            </div>
          </div>

          <div className="rounded-xl border border-[var(--emerald)]/30 bg-[var(--bg-ivory)] p-4 text-xs">
            <span className="font-semibold">Payment Method:</span> Cash on Delivery (PKR)
          </div>

          <button
            type="submit"
            disabled={items.length === 0 || isSubmitting}
            className="w-full rounded-full bg-[var(--emerald)] py-3 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--emerald-hover)] disabled:opacity-40 cursor-pointer"
          >
            {isSubmitting ? 'Placing Order...' : `Place Order (${formatPKR(subtotal())})`}
          </button>
        </form>

        <div className="h-fit rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-surface)] p-6 space-y-3">
          <h2 className="font-serif text-xl font-semibold">Bag Summary</h2>
          {items.map((i) => (
            <div key={i.variantSizeId} className="flex justify-between text-xs">
              <span>
                {i.productName} ({i.size}) × {i.quantity}
              </span>
              <span className="font-medium">{formatPKR(i.unitPrice * i.quantity)}</span>
            </div>
          ))}
          <div className="border-t border-[var(--border-soft)] pt-3 flex justify-between text-sm font-semibold">
            <span>Total</span>
            <span>{formatPKR(subtotal())}</span>
          </div>
        </div>
      </div>
    </div>
  );
}
