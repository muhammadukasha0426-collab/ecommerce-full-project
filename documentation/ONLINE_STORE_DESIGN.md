# Online Store — Design & Architecture

App: `online-store/` — React 18 + Vite + TypeScript + Tailwind CSS. Dev port 5174. Fully independent design system from the admin dashboard.

## 1. Dependencies (planned)
`react-router-dom`, `@tanstack/react-query`, `zustand` (cart UI/auth/session, selected-variant state), `axios`, `three`, `@react-three/fiber`, `@react-three/drei`, `gsap` (+ `ScrollTrigger`), `framer-motion`, `lenis`, `react-hook-form` + `zod`, `react-helmet-async` (meta), `clsx`. Fonts self-hosted (Cormorant Garamond/Playfair Display + Jost/Inter via `@fontsource`). No paid libs.

## 2. Visual design system — "Mehraab Editorial"
- **Mood:** quiet luxury, Pakistani heritage (arches/mehrab motifs, subtle jaali pattern as dividers), editorial magazine layouts, generous whitespace, large photography.
- **Palette:** ivory `#FAF7F2` (base), parchment `#F1EBE1`, ink `#1A1614`, warm taupe `#8C7B6B`, deep emerald `#0F3D33` (brand), antique gold `#B08D57` (accent/lines), blush `#E9D8D0`, sale/alert garnet `#8E1B2E`. 
- **Type:** Display serif (Cormorant Garamond, light/italic for hero & headings, large with tight tracking); body sans (Jost) 15–17px; small caps tracked labels (`0.18em`) for navigation/categories.
- **Components:** square-ish buttons (2px radius) with underline-reveal links, thin 1px gold hairlines, arch-shaped image masks for category tiles, minimal product cards (image swap on hover, color swatches, quick-add).
- **Motion:** Lenis smooth scroll (disabled for reduced-motion & inside 3D canvas); GSAP ScrollTrigger for hero parallax, text reveals, pinned editorial sections, horizontal collection scroller; Framer Motion for page/route transitions, drawers (cart), modals, shared-element product image transitions. Animations never block content; durations 0.4–0.9s, `power3.out`.
- **Mobile-first:** breakpoints 360/640/1024/1440; bottom-sheet pickers for size/color on mobile; sticky add-to-cart bar; 44px touch targets.

## 3. Pages & routes
| # | Page | Route | Notes |
|---|---|---|---|
| 1 | Home | `/` | Hero (video/image), arch category tiles, new arrivals, featured collection editorial, craftsmanship story, reviews, newsletter |
| 2 | Shop/Collections | `/shop` | filters (category, color, size, price, fabric), sort, infinite/paged grid |
| 3 | Category / Collection | `/category/:slug`, `/collections/:slug` | banner + subcategory chips; collections = curated groups (e.g. Eid, Bridal) |
| 4 | Search | `/search?q=` | suggestions, results, empty state |
| 5 | Product detail | `/product/:slug` | see §4 |
| 6 | Wishlist | `/wishlist` | |
| 7 | Cart | `/cart` (+ slide-in drawer) | |
| 8 | Checkout | `/checkout` | **guest or logged-in** (no forced registration): contact (email, phone) → delivery address → payment (COD) → review; optional "create account" offer after order |
| 9 | Auth | `/login`, `/register`, `/forgot-password`, `/reset-password` | |
| 10 | Account | `/account`, `/account/addresses`, `/account/profile` | |
| 11 | Order history | `/account/orders`, `/account/orders/:orderNumber` | return request |
| 12 | Order tracking | `/track-order`, `/track-order/:token` (emailed link) | guests: order number + email/phone or token; timeline; `noindex` |
| 13–17 | About, Contact, FAQs, Privacy, Returns & Exchange | `/about`, `/contact`, `/faqs`, `/privacy-policy`, `/returns-exchange` | content-driven; FAQ accordion |
| — | 404 / error | `*` | |

## 4. Product Detail Page
Layout desktop: left sticky gallery (thumbnail rail + large image, zoom, video slide, **2D/3D toggle**), right purchase panel (name, rating, price + compare-at + % off, color swatches, size selector with stock/“Only 2 left”, size guide modal, qty, Add to cart, Wishlist, delivery info/COD/returns accordions). Below: description & specs, reviews (summary, list, form for verified buyers), related products. Mobile: swipe gallery, sticky bottom CTA.

**Single source of truth:** `useProductSelection` (Zustand slice, keyed by product) holds `{variantId, variantSizeId, mode: '2d'|'3d', galleryIndex}`. Derived selectors feed gallery, viewer, SKU, price, stock, CTA. Selection mirrored to URL (`?color=emerald&size=M`) for shareable links. Details in THREE_D_PRODUCT_ARCHITECTURE.md.

## 5. Folder architecture (`online-store/src`)
```
src/
├── app/            router.tsx, providers.tsx, layouts (MainLayout, AccountLayout, CheckoutLayout), guards
├── assets/         fonts/, svg/ (motifs), static images
├── components/
│   ├── ui/         Button, Input, Select, Accordion, Modal, Drawer, Skeleton, Rating, Price, Badge, Breadcrumb
│   ├── layout/     Header (mega menu), Footer, MobileMenu, AnnouncementBar, CartDrawer, SearchOverlay
│   ├── product/    ProductCard, ProductGrid, ColorSwatches, SizeSelector, SizeGuideModal, Gallery, PurchasePanel, ReviewList
│   └── motion/     Reveal, SplitText, Parallax, PageTransition, SmoothScrollProvider (Lenis ↔ GSAP ticker)
├── features/       home, shop, search, product (hooks: useProduct, useProductSelection), cart, wishlist, checkout, auth, account, orders, tracking, content
├── three/          ProductViewer.tsx (lazy), GarmentModel.tsx, SceneLights.tsx, ViewerControls.tsx, materials/, loaders/ (Draco/KTX2 setup), capability.ts (WebGL/perf detection), Viewer2DFallback.tsx
├── pages/          route components (lazy)
├── lib/            apiClient.ts, queryClient.ts, format.ts (PKR), seo.ts, analytics.ts
├── store/          cart-ui-store, auth-store, selection-store
├── hooks/
├── types/
├── styles/         tokens.css, fonts.css, index.css
└── main.tsx
public/             favicon, robots.txt, draco/ (decoder), basis/ (KTX2 transcoder)
```

## 6. SEO, performance, accessibility
- SEO: see §7 (authoritative). Summary: per-route `<title>`/meta/OG via helmet, JSON-LD `Product`/`BreadcrumbList`/`Organization`, `sitemap.xml` generated by backend endpoint, canonical URLs, clean slugs. **Because Vite is CSR**, add build-time prerender of static/marketing routes and a bot-prerender approach (e.g. `vite-plugin-prerender`/prerender service) for catalog pages — decided in Command 05; fallback plan: migrate store to a Vite SSR setup if needed.
- Performance targets: LCP < 2.5s on 4G mobile, CLS < 0.1, JS initial < 200 KB gz (three.js/R3F, GSAP ScrollTrigger lazy-loaded per route), responsive `srcset` + WebP/AVIF, `loading="lazy"`, `fetchpriority` on hero, font `swap` + preload.
- Accessibility: WCAG 2.1 AA, keyboard-operable gallery/swatches/viewer (arrow keys rotate, +/- zoom), `aria-live` for stock changes, visible focus, alt text from backend, reduced-motion honored (no smooth-scroll/GSAP scrub, static hero).
- Security: access token in memory, refresh cookie; no secrets; sanitize any rich text from API.

## 7. SEO architecture (authoritative; supersedes earlier CSR+prerender note)

### 7.1 Rendering strategy evaluation
| Option | Verdict |
|---|---|
| Pure CSR + bot prerender service | Rejected: extra moving part, stale or cloaked content risk, weak social-share previews. |
| Build-time SSG for everything | Fine for static pages; poor for catalog (price/stock change often → constant rebuilds). Used **only** for About, FAQs, policies, Contact. |
| **Vite SSR (React `renderToPipeableStream`) + CDN caching** | **Chosen** for home, category, collection, shop (unfiltered), product, search landing. Fresh data, full HTML for crawlers and social bots, still Vite/React as required. |
| Next.js | Not used: stack was specified as Vite; would be a re-platform. Remains the documented escape hatch if the Command 05 spike fails. |

Private/transactional routes (`/cart`, `/checkout`, `/account/**`, `/track-order/**`, `/login`) are client-rendered, `noindex, nofollow`. A small Node server (`online-store/server/`, Express + compression) serves SSR and static assets; it calls the backend REST API only (no DB). Entries: `src/entry-client.tsx`, `src/entry-server.tsx`. The 3D canvas, Lenis and GSAP are client-only (guarded, lazy) and never break SSR; SSR output includes the 2D gallery and a poster for the viewer. Responses: `Cache-Control: public, s-maxage=300, stale-while-revalidate=600` behind a CDN; data prefetched via TanStack Query dehydrate/hydrate. **Command 05 starts with a spike** (SSR product page + hydration + R3F lazy) to confirm before building all pages.

### 7.2 Metadata, canonicals, social
- Backend returns `seo{title,description,canonicalPath,ogImage,noindex}` for products, categories, collections (admin-editable; fallbacks generated from name/description).
- `react-helmet-async` renders `<title>`, meta description, `<link rel=canonical>` (absolute URL from `SITE_URL`), Open Graph (`og:type=product`, title, description, image 1200×630, `product:price:amount`/`currency=PKR`), Twitter `summary_large_image`.
- Canonical rules: product → `/product/:slug` (color/size query params canonicalize to base; selection stays shareable). Category/collection → base path. Pages with filters/sort/search params → canonical to base listing plus `noindex,follow`; pagination `?page=n` self-canonical and indexable. Trailing slash and lowercase normalized with 301; changed slugs 301 via `slug_redirects`.
- Unavailable/archived products: `410`/redirect to category; out-of-stock stays indexable with `OutOfStock` availability.

### 7.3 Structured data (JSON-LD, server-rendered)
`Product` (with `ProductGroup` + `hasVariant` per color: sku, color, size, image, `Offer` with `price`, `priceCurrency: PKR`, `availability`, `itemCondition`, `shippingDetails`, `hasMerchantReturnPolicy`), `AggregateRating` + `Review` only when real approved reviews exist, `BreadcrumbList`, `CollectionPage`/`ItemList` for listings, `Organization`, `WebSite` + `SearchAction`, `FAQPage` for FAQs.

### 7.4 Discovery
`robots.txt` (blocks cart/checkout/account/track/search params, lists sitemap), sitemap index with split sitemaps (products with image entries, categories, collections, pages) built from `/store/seo/sitemap/*` and cached, `lastmod` from `updated_at`. Image `alt` text required in admin product media. Clean keyword slugs, semantic headings (one `h1`), internal linking via breadcrumbs and related products, lazy images with explicit dimensions (CLS), Core Web Vitals budgets in §6.
