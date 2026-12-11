import { lazy, Suspense } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { StoreLayout } from '@/app/StoreLayout';
import { HomePage } from '@/features/home/HomePage';
import { PolicyPage } from '@/features/pages/PolicyPage';

const ShopPage = lazy(() => import('@/features/shop/ShopPage').then((m) => ({ default: m.ShopPage })));
const ProductDetailPage = lazy(() =>
  import('@/features/product/ProductDetailPage').then((m) => ({ default: m.ProductDetailPage })),
);
const CartPage = lazy(() => import('@/features/cart/CartPage').then((m) => ({ default: m.CartPage })));
const CheckoutPage = lazy(() => import('@/features/checkout/CheckoutPage').then((m) => ({ default: m.CheckoutPage })));
const AccountPage = lazy(() => import('@/features/account/AccountPage').then((m) => ({ default: m.AccountPage })));

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: 1, refetchOnWindowFocus: false } },
});

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Suspense fallback={<div className="p-12 text-center text-xs text-[var(--text-muted)]">Loading...</div>}>
          <Routes>
            <Route element={<StoreLayout />}>
              <Route index element={<HomePage />} />
              <Route path="shop" element={<ShopPage />} />
              <Route path="product/:slug" element={<ProductDetailPage />} />
              <Route path="cart" element={<CartPage />} />
              <Route path="checkout" element={<CheckoutPage />} />
              <Route path="account" element={<AccountPage />} />
              <Route
                path="about"
                element={
                  <PolicyPage
                    title="About MEHRAAB"
                    body="MEHRAAB is a Pakistani women's couture house dedicated to heirloom embroidery, pure fabrics, and contemporary silhouettes. [Editable brand story]"
                  />
                }
              />
              <Route
                path="contact"
                element={
                  <PolicyPage
                    title="Contact Us"
                    body="Client Care: care@mehraab.pk • Lahore Atelier. [Editable contact details]"
                  />
                }
              />
              <Route
                path="privacy-policy"
                element={<PolicyPage title="Privacy Policy" body="Customer data is protected and never sold to third parties. [Editable policy]" />}
              />
              <Route
                path="terms"
                element={<PolicyPage title="Terms & Conditions" body="All prices are listed in PKR. Cash on Delivery orders are subject to confirmation. [Editable terms]" />}
              />
              <Route
                path="shipping-policy"
                element={<PolicyPage title="Shipping Policy" body="Nationwide delivery across Pakistan within 3–5 business days. [Editable shipping policy]" />}
              />
              <Route
                path="return-policy"
                element={<PolicyPage title="Return Policy" body="Unused items with original tags may be returned within 7 days of delivery. [Editable return policy]" />}
              />
            </Route>
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </Suspense>
      </BrowserRouter>
    </QueryClientProvider>
  );
}

export default App;
