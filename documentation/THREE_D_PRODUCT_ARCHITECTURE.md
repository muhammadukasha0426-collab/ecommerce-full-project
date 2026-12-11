# Dynamic Variant & 3D Product Architecture

## 1. Problem & principles
A color is not just a HEX: embroidered/printed lawn, chiffon, velvet cannot be reproduced by tinting. So each **color variant owns its own asset set**, and the 3D viewer renders from **assets**, with HEX used only as a UI swatch/fallback tint.

Asset resolution per variant (first match wins):
1. **Variant-specific GLB** (`product_3d_models.variant_id = V`, active) — different geometry/baked embroidery.
2. **Shared product GLB + variant texture set** (`variant_id NULL` model + `texture_assets.variant_id = V`) — same garment mesh, swap PBR maps (albedo, normal, roughness, embroidery overlay/alpha) per mesh target.
3. **Shared GLB + solid color tint** from `material_config_json` / `hex_code` — plain fabrics only.
4. **No 3D** → 2D gallery only (3D toggle hidden).

## 2. Data model (see DATABASE_DESIGN.md)
`products` → `product_variants` (color; `material_config_json`) → `variant_sizes` (SKU, stock). `product_media(variant_id)`, `product_3d_models(product_id, variant_id?)`, `texture_assets(model_id?, variant_id?, role, mesh_target, repeat_u/v)`.

`material_config_json` example (keyed by GLB material/mesh name):
```json
{ "Kameez": { "baseColor": "#0B6B4F", "roughness": 0.85, "metalness": 0.0, "sheen": 0.6, "normalScale": 0.8 },
  "Dupatta": { "baseColor": "#F5E9D6", "roughness": 0.7, "transparent": true } }
```
`mesh_map_json` on the model maps logical parts (`kameez`, `dupatta`, `trouser`) → material names, so admin UI shows friendly names.

## 3. Synchronization architecture (storefront)

Single store `selection-store` (per product page):
```ts
type Selection = { variantId: number; variantSizeId: number | null; mode: '2d' | '3d'; galleryIndex: number };
```
Derived (memoized selectors, no duplicated state):
```
variant        = product.variants.find(v => v.id === variantId)
size           = variant.sizes.find(s => s.variantSizeId === variantSizeId)
images/videos  = variant.images ∪ product-shared media (variantId null)
model3d        = variant.model3d ?? product.sharedModel3d
sku/price/stock= size ?? variant defaults
cartPayload    = { variantSizeId, quantity }   // only a size row is addable
```
```mermaid
sequenceDiagram
  participant U as User
  participant S as selection-store
  participant G as Gallery
  participant V as 3D Viewer
  participant P as PurchasePanel
  U->>S: selectColor(variantId)
  S-->>G: images of variant, galleryIndex=0
  S-->>V: model3d / textures / material config
  S-->>P: price, SKU, per-size stock (keep size if still available, else clear)
  U->>S: selectSize(variantSizeId)
  S-->>P: SKU, stock, CTA state
  U->>P: Add to cart
  P->>API: POST /store/cart/items {variantSizeId, qty}
```
Rules: changing color keeps selected size if that size exists & in stock for the new color, otherwise clears it and prompts; out-of-stock sizes are shown disabled (not hidden); URL query mirrors selection; server revalidates price/stock on cart and checkout (client values are never trusted). Preload next/hover color's first image and textures (not GLBs) for instant switching.

## 4. Viewer (online-store/src/three)
- Stack: `three`, `@react-three/fiber`, `@react-three/drei` (`useGLTF`, `useTexture`, `OrbitControls`, `Environment`, `ContactShadows`/`AccumulativeShadows`, `Html`, `Bounds`/`Center`, `useProgress`, `PresentationControls` optional).
- **Lazy loading:** `React.lazy(() => import('three/ProductViewer'))` rendered only when user toggles 3D (or when scrolled into view with `IntersectionObserver`); poster image (`poster_url`) shown until ready; whole three bundle excluded from the initial chunk.
- **Scene:** neutral studio HDRI (small 1k `.hdr`/`.exr`, from `Environment preset` or self-hosted), key + fill directional lights with soft shadows, `ContactShadows` floor, `ACESFilmic` tone mapping, `sRGB` output, `dpr=[1, 1.75]`, `frameloop="demand"` (render on interaction/animation only).
- **Materials:** `MeshPhysicalMaterial`/GLTF PBR; `sheen` for silk/velvet; texture color spaces: albedo/embroidery sRGB, normal/roughness/AO linear; anisotropy 8; embroidery as additional albedo/emissive-less overlay or alpha-mapped layer.
- **Variant switch:** (a) different GLB → `useGLTF` with key change, cross-fade via opacity/`Suspense`, dispose previous (`useGLTF.clear`/manual `dispose()` of geometries/materials/textures); (b) same GLB → mutate material props & swap textures with `useTexture`, short lerp for color changes.
- **Interactions:** `OrbitControls` (360° rotate, damping, zoom limits `minDistance/maxDistance`, `maxPolarAngle`, pan disabled, touch: one-finger rotate, two-finger pinch zoom), Reset camera button (animate to `default_camera_json`), Fullscreen (Fullscreen API on container, fallback CSS fixed overlay on iOS), auto-rotate until first interaction, keyboard controls.
- **Fallback:** `capability.ts` checks WebGL2/WebGL1 support, `navigator.deviceMemory`, `hardwareConcurrency`, `prefers-reduced-data`, `saveData`, context loss events → show `Viewer2DFallback` (360° poster / gallery) with notice. `webglcontextlost` handled gracefully. 3D toggle hidden if no model.
- **Error boundary** around canvas; asset failure → 2D mode, never blocks purchase.

## 5. Asset pipeline & optimization budgets
| Asset | Format | Budget |
|---|---|---|
| Model | GLB, Draco (geometry) + meshopt optional, ≤ 50k tris | ≤ 5 MB target, 15 MB hard limit |
| Textures | WebP/JPEG (or KTX2/Basis for GPU compression), power-of-two, 2048² max for albedo/embroidery, 1024² for others | ≤ 4 MB each |
| Poster | WebP 1200px | ≤ 150 KB |
Authoring guidance (documented for the designer): Blender export (+Y up, meters, apply transforms, named materials `Kameez/Dupatta/Trouser`), gltf-transform CLI for dedup/prune/Draco/texture resize (used offline or in backend task later). Backend validates GLB magic (`glTF`), size, materials listed, then status `READY`; admin sees warnings (too heavy). Draco/KTX2 decoders self-hosted in `online-store/public/`.

## 6. Admin management (Command 03/04)
Per-color 3D tab: upload GLB (or choose "use product model"), detect materials/mesh names from GLB (parse JSON chunk client-side), map parts → textures per role, edit tint/roughness/sheen, set default camera, preview, activate. Validation summary (size, tri estimate, missing textures).

## 7. Caching & delivery
Hashed filenames + `Cache-Control: public, max-age=31536000, immutable`; gzip/brotli for GLB where host supports; `preload` hint only for default variant's poster; HTTP range not required.

## 8. Test plan
Unit: selection-store reducers & selectors (size retention, stock gating). Integration: color switch updates gallery/3D/SKU/price/stock/cart payload. Manual device matrix: iOS Safari, Android Chrome, low-end device, WebGL disabled.
