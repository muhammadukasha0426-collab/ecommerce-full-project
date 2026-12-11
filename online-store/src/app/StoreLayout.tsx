import { useState } from 'react';
import { Link, NavLink, Outlet } from 'react-router-dom';
import { Menu, ShoppingBag, User, X } from 'lucide-react';
import { useCartStore } from '@/stores/cartStore';
import { useAuthStore } from '@/stores/authStore';
import { CartDrawer } from '@/components/cart/CartDrawer';

export function StoreLayout() {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const { totalCount, setDrawerOpen } = useCartStore();
  const user = useAuthStore((s) => s.user);
  const count = totalCount();

  const navLinks = [
    { label: 'Home', to: '/' },
    { label: 'Shop', to: '/shop' },
    { label: 'About', to: '/about' },
    { label: 'Contact', to: '/contact' },
  ];

  return (
    <div className="flex min-h-screen flex-col bg-[var(--bg-ivory)] text-[var(--text-ink)]">
      {/* Announcement */}
      <div className="bg-[var(--emerald)] px-4 py-1.5 text-center text-[11px] tracking-widest uppercase text-white">
        Cash on Delivery Nationwide Across Pakistan • Interactive 3D Couture Previews
      </div>

      {/* Header */}
      <header className="sticky top-0 z-40 border-b border-[var(--border-soft)] bg-[var(--bg-ivory)]/95 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => setMobileMenuOpen(true)}
              aria-label="Open menu"
              className="rounded-lg p-2 md:hidden cursor-pointer"
            >
              <Menu className="h-5 w-5" />
            </button>
            <Link to="/" className="font-serif text-2xl font-semibold tracking-[0.18em] text-[var(--text-ink)]">
              MEHRAAB
            </Link>
          </div>

          <nav className="hidden md:flex items-center gap-8" aria-label="Primary">
            {navLinks.map((l) => (
              <NavLink
                key={l.to}
                to={l.to}
                end={l.to === '/'}
                className={({ isActive }) =>
                  `text-xs font-medium uppercase tracking-[0.15em] transition-colors ${
                    isActive ? 'text-[var(--emerald)]' : 'text-[var(--text-muted)] hover:text-[var(--text-ink)]'
                  }`
                }
              >
                {l.label}
              </NavLink>
            ))}
          </nav>

          <div className="flex items-center gap-3">
            <Link
              to="/account"
              aria-label="Customer Account"
              className="inline-flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-medium text-[var(--text-ink)] hover:bg-[var(--bg-sand)]"
            >
              <User className="h-4 w-4" />
              <span className="hidden sm:inline">{user ? user.firstName : 'Account'}</span>
            </Link>

            <button
              type="button"
              onClick={() => setDrawerOpen(true)}
              aria-label="Open shopping bag"
              className="relative inline-flex items-center gap-1.5 rounded-full bg-[var(--text-ink)] px-3.5 py-1.5 text-xs font-medium text-white hover:opacity-90 cursor-pointer"
            >
              <ShoppingBag className="h-3.5 w-3.5" />
              <span>{count}</span>
            </button>
          </div>
        </div>
      </header>

      {/* Mobile menu */}
      {mobileMenuOpen && (
        <div className="fixed inset-0 z-50 flex md:hidden">
          <div className="fixed inset-0 bg-black/40" onClick={() => setMobileMenuOpen(false)} />
          <div className="relative z-10 flex w-72 flex-col bg-[var(--bg-surface)] p-6">
            <div className="flex items-center justify-between border-b border-[var(--border-soft)] pb-4">
              <span className="font-serif text-xl font-semibold tracking-widest">MEHRAAB</span>
              <button type="button" onClick={() => setMobileMenuOpen(false)} className="cursor-pointer">
                <X className="h-5 w-5" />
              </button>
            </div>
            <nav className="mt-6 flex flex-col gap-4">
              {navLinks.map((l) => (
                <Link
                  key={l.to}
                  to={l.to}
                  onClick={() => setMobileMenuOpen(false)}
                  className="text-sm font-medium uppercase tracking-wider"
                >
                  {l.label}
                </Link>
              ))}
            </nav>
          </div>
        </div>
      )}

      <main className="flex-1">
        <Outlet />
      </main>

      <footer className="border-t border-[var(--border-soft)] bg-[var(--bg-sand)]/60">
        <div className="mx-auto grid max-w-7xl grid-cols-1 gap-8 px-4 py-12 sm:grid-cols-2 lg:grid-cols-4 sm:px-6 lg:px-8">
          <div>
            <h3 className="font-serif text-xl font-semibold tracking-[0.15em]">MEHRAAB</h3>
            <p className="mt-3 text-xs leading-relaxed text-[var(--text-muted)]">
              Contemporary Pakistani women&apos;s couture crafted in pure lawn, hand-embellished chiffon, and raw silk.
            </p>
          </div>
          <div>
            <h4 className="text-xs font-semibold uppercase tracking-wider">Collections</h4>
            <ul className="mt-3 space-y-2 text-xs text-[var(--text-muted)]">
              <li><Link to="/shop" className="hover:text-[var(--text-ink)]">All Couture</Link></li>
              <li><Link to="/shop?q=Lawn" className="hover:text-[var(--text-ink)]">Embroidered Lawn</Link></li>
              <li><Link to="/shop?q=Chiffon" className="hover:text-[var(--text-ink)]">Festive Formals</Link></li>
            </ul>
          </div>
          <div>
            <h4 className="text-xs font-semibold uppercase tracking-wider">Client Care</h4>
            <ul className="mt-3 space-y-2 text-xs text-[var(--text-muted)]">
              <li><Link to="/shipping-policy" className="hover:text-[var(--text-ink)]">Shipping Policy</Link></li>
              <li><Link to="/return-policy" className="hover:text-[var(--text-ink)]">Return Policy</Link></li>
              <li><Link to="/contact" className="hover:text-[var(--text-ink)]">Contact Us</Link></li>
            </ul>
          </div>
          <div>
            <h4 className="text-xs font-semibold uppercase tracking-wider">Legal</h4>
            <ul className="mt-3 space-y-2 text-xs text-[var(--text-muted)]">
              <li><Link to="/privacy-policy" className="hover:text-[var(--text-ink)]">Privacy Policy</Link></li>
              <li><Link to="/terms" className="hover:text-[var(--text-ink)]">Terms &amp; Conditions</Link></li>
              <li><Link to="/about" className="hover:text-[var(--text-ink)]">About MEHRAAB</Link></li>
            </ul>
          </div>
        </div>
        <div className="border-t border-[var(--border-soft)] py-4 text-center text-[11px] text-[var(--text-muted)]">
          © {new Date().getFullYear()} MEHRAAB. All rights reserved. Prices in PKR.
        </div>
      </footer>

      <CartDrawer />
    </div>
  );
}
