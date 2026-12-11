import { Link } from 'react-router-dom';
import { ArrowRight, Sparkles } from 'lucide-react';
import { motion } from 'framer-motion';

const COLLECTIONS = [
  {
    title: 'Zari Lawn Edit',
    subtitle: 'Breathable Swiss lawn with delicate tilla embroidery',
    tag: 'New Arrivals',
    href: '/shop?q=Lawn',
  },
  {
    title: 'Noor Festive Formals',
    subtitle: 'Hand-embellished pure chiffon & organza ensembles',
    tag: 'Signature',
    href: '/shop?q=Chiffon',
  },
  {
    title: 'Meher Silk Pret',
    subtitle: 'Effortless raw silk silhouettes for evening gatherings',
    tag: 'Trending',
    href: '/shop?q=Silk',
  },
];

export function HomePage() {
  return (
    <div>
      {/* Editorial Hero */}
      <section className="relative overflow-hidden border-b border-[var(--border-soft)] bg-[var(--bg-sand)]">
        <div className="mx-auto grid max-w-7xl grid-cols-1 items-center gap-10 px-4 py-16 sm:px-6 lg:grid-cols-2 lg:py-24 lg:px-8">
          <motion.div
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5 }}
          >
            <span className="inline-flex items-center gap-1.5 rounded-full border border-[var(--champagne)]/40 bg-[var(--champagne-soft)] px-3.5 py-1 text-[11px] font-medium uppercase tracking-[0.18em] text-[var(--emerald)]">
              <Sparkles className="h-3 w-3" /> Winter / Festive &apos;26
            </span>
            <h1 className="mt-5 font-serif text-4xl font-semibold leading-[1.1] tracking-tight sm:text-5xl lg:text-6xl">
              Heirloom Craftsmanship, <br />
              <span className="italic text-[var(--emerald)]">Modern Silhouette.</span>
            </h1>
            <p className="mt-5 max-w-lg text-sm leading-relaxed text-[var(--text-muted)]">
              MEHRAAB brings together Pakistani artisan embroidery, pure fabrics, and interactive 360° 3D garment
              previews — delivered nationwide with Cash on Delivery.
            </p>
            <div className="mt-8 flex flex-wrap gap-4">
              <Link
                to="/shop"
                className="inline-flex items-center gap-2 rounded-full bg-[var(--emerald)] px-7 py-3 text-xs font-semibold uppercase tracking-[0.15em] text-white hover:bg-[var(--emerald-hover)]"
              >
                Explore Collection <ArrowRight className="h-4 w-4" />
              </Link>
              <Link
                to="/about"
                className="inline-flex items-center rounded-full border border-[var(--border-soft)] bg-[var(--bg-surface)] px-7 py-3 text-xs font-semibold uppercase tracking-[0.15em] hover:bg-[var(--bg-sand)]"
              >
                Our Atelier
              </Link>
            </div>
          </motion.div>

          <div className="relative flex aspect-[4/5] items-center justify-center rounded-3xl border border-[var(--border-soft)] bg-gradient-to-br from-[#ece5d8] to-[#dfd5c5] p-8 text-center">
            <div>
              <p className="font-serif text-3xl italic text-[var(--emerald)]">MEHRAAB</p>
              <p className="mt-2 text-xs uppercase tracking-[0.25em] text-[var(--text-muted)]">
                Lahore • Karachi • Islamabad
              </p>
            </div>
          </div>
        </div>
      </section>

      {/* Featured Collections */}
      <section className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8">
        <div className="flex items-end justify-between">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-[0.2em] text-[var(--champagne)]">Curated</p>
            <h2 className="mt-1 font-serif text-3xl font-semibold">Featured Collections</h2>
          </div>
          <Link to="/shop" className="text-xs font-medium uppercase tracking-wider text-[var(--emerald)] hover:underline">
            View All
          </Link>
        </div>

        <div className="mt-8 grid grid-cols-1 gap-6 md:grid-cols-3">
          {COLLECTIONS.map((c) => (
            <Link
              key={c.title}
              to={c.href}
              className="group rounded-2xl border border-[var(--border-soft)] bg-[var(--bg-surface)] p-6 transition-shadow hover:shadow-lg"
            >
              <span className="text-[10px] font-semibold uppercase tracking-[0.2em] text-[var(--champagne)]">
                {c.tag}
              </span>
              <h3 className="mt-2 font-serif text-2xl font-semibold group-hover:text-[var(--emerald)]">{c.title}</h3>
              <p className="mt-2 text-xs leading-relaxed text-[var(--text-muted)]">{c.subtitle}</p>
              <span className="mt-5 inline-flex items-center gap-1.5 text-xs font-medium text-[var(--emerald)]">
                Shop Now <ArrowRight className="h-3.5 w-3.5 transition-transform group-hover:translate-x-1" />
              </span>
            </Link>
          ))}
        </div>
      </section>
    </div>
  );
}
