import { useState, type ChangeEvent } from 'react';
import { Box, Image as ImageIcon, Plus, Trash2, Upload } from 'lucide-react';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card, CardHeader } from '@/components/ui/Card';
import { Input } from '@/components/ui/Input';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { PreviewBanner } from '@/components/feedback/PreviewBanner';
import { useToastStore } from '@/stores/toastStore';
import type { ProductVariantDraft } from '@/types/domain';
import { formatBytes } from '@/utils/format';

export function ProductFormPage() {
  const pushToast = useToastStore((s) => s.push);
  const [name, setName] = useState('');
  const [slug, setSlug] = useState('');
  const [category, setCategory] = useState('Lawn');
  const [brand, setBrand] = useState('MEHRAAB');
  const [basePrice, setBasePrice] = useState('12500');
  const [compareAtPrice, setCompareAtPrice] = useState('15000');
  const [fabric, setFabric] = useState('Pure Swiss Lawn');
  const [description, setDescription] = useState('');
  const [seoTitle, setSeoTitle] = useState('');
  const [seoDescription, setSeoDescription] = useState('');
  const [status, setStatus] = useState<'DRAFT' | 'PUBLISHED' | 'ARCHIVED'>('DRAFT');

  const [variants, setVariants] = useState<ProductVariantDraft[]>([
    {
      id: 'var-1',
      colorName: 'Emerald',
      hexCode: '#0B6B4F',
      priceAdjustment: 0,
      isDefault: true,
      available: true,
      sizes: [
        { id: 'sz-1', sizeCode: 'S', sku: 'MHB-ZEL-EMR-S', priceAdjustment: 0, stock: 10, available: true },
        { id: 'sz-2', sizeCode: 'M', sku: 'MHB-ZEL-EMR-M', priceAdjustment: 0, stock: 12, available: true },
      ],
      imageNames: [],
      model3dFilename: null,
      model3dSizeBytes: null,
      textureFilename: null,
    },
  ]);

  const addVariant = () => {
    setVariants((prev) => [
      ...prev,
      {
        id: crypto.randomUUID(),
        colorName: 'Ivory',
        hexCode: '#F3EFE6',
        priceAdjustment: 0,
        isDefault: false,
        available: true,
        sizes: [
          { id: crypto.randomUUID(), sizeCode: 'M', sku: '', priceAdjustment: 0, stock: 0, available: true },
        ],
        imageNames: [],
        model3dFilename: null,
        model3dSizeBytes: null,
        textureFilename: null,
      },
    ]);
  };

  const handleMediaSelect = (variantId: string, e: ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files ?? []);
    const valid = files.filter((f) => f.size <= 8 * 1024 * 1024);
    if (valid.length < files.length) {
      pushToast({ title: 'Some files exceeded 8 MB limit', variant: 'warning' });
    }
    setVariants((prev) =>
      prev.map((v) => (v.id === variantId ? { ...v, imageNames: [...v.imageNames, ...valid.map((f) => f.name)] } : v)),
    );
  };

  const handleModel3dSelect = (variantId: string, e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (!file.name.toLowerCase().endsWith('.glb') && !file.name.toLowerCase().endsWith('.gltf')) {
      pushToast({ title: 'Unsupported 3D format', description: 'Only .glb or .gltf files are allowed', variant: 'error' });
      return;
    }
    if (file.size > 15 * 1024 * 1024) {
      pushToast({ title: '3D model too large', description: 'Maximum size is 15 MB', variant: 'error' });
      return;
    }
    setVariants((prev) =>
      prev.map((v) => (v.id === variantId ? { ...v, model3dFilename: file.name, model3dSizeBytes: file.size } : v)),
    );
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="Product Atelier"
        description="Configure product details, color variants, SKUs, media, and 3D GLB assets."
        actions={
          <Button
            variant="gold"
            onClick={() =>
              pushToast({
                title: 'Backend catalog endpoint pending',
                description: 'POST /api/v1/admin/products will be connected in Command 04/06.',
                variant: 'info',
              })
            }
          >
            Save Product Draft
          </Button>
        }
      />

      <PreviewBanner endpointNote="Product & media upload endpoints (POST /admin/products, POST /admin/products/{id}/media, POST /admin/variants/{vid}/model3d) will be connected in Command 04/06." />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <div className="space-y-6 lg:col-span-2">
          {/* Basic Info */}
          <Card>
            <CardHeader title="Basic Information" description="Core product identity and fabric details" />
            <div className="space-y-4 p-5">
              <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                <Input label="Product Name" placeholder="Zari Embroidered Lawn Suit" value={name} onChange={(e) => setName(e.target.value)} />
                <Input label="URL Slug" placeholder="zari-embroidered-lawn-suit" value={slug} onChange={(e) => setSlug(e.target.value)} />
              </div>
              <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <Input label="Category" value={category} onChange={(e) => setCategory(e.target.value)} />
                <Input label="Brand" value={brand} onChange={(e) => setBrand(e.target.value)} />
                <Input label="Fabric" value={fabric} onChange={(e) => setFabric(e.target.value)} />
              </div>
              <div>
                <label className="mb-1.5 block text-xs font-medium text-[var(--text-secondary)]">Description</label>
                <textarea
                  rows={4}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Detailed craftsmanship, embroidery notes, and care instructions..."
                  className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-surface)] p-3 text-sm focus:border-[var(--accent-gold)] focus:outline-none"
                />
              </div>
            </div>
          </Card>

          {/* Variants, SKUs, Media & 3D */}
          <Card>
            <CardHeader
              title="Color Variants, SKUs, Media & 3D"
              description="Each color owns its gallery, 3D GLB model, and size SKUs"
              action={
                <Button variant="secondary" size="sm" icon={<Plus className="h-3.5 w-3.5" />} onClick={addVariant}>
                  Add Color Variant
                </Button>
              }
            />
            <div className="divide-y divide-[var(--border-subtle)]">
              {variants.map((variant, idx) => (
                <div key={variant.id} className="space-y-4 p-5">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <div className="flex items-center gap-3">
                      <input
                        type="color"
                        aria-label={`Color picker for variant ${idx + 1}`}
                        value={variant.hexCode}
                        onChange={(e) =>
                          setVariants((prev) =>
                            prev.map((v) => (v.id === variant.id ? { ...v, hexCode: e.target.value } : v)),
                          )
                        }
                        className="h-9 w-9 cursor-pointer rounded border border-[var(--border-subtle)] bg-transparent"
                      />
                      <Input
                        value={variant.colorName}
                        onChange={(e) =>
                          setVariants((prev) =>
                            prev.map((v) => (v.id === variant.id ? { ...v, colorName: e.target.value } : v)),
                          )
                        }
                        placeholder="Color name"
                      />
                      <Badge tone="neutral">{variant.hexCode}</Badge>
                    </div>
                    {variants.length > 1 && (
                      <Button
                        variant="ghost"
                        size="sm"
                        icon={<Trash2 className="h-3.5 w-3.5" />}
                        onClick={() => setVariants((prev) => prev.filter((v) => v.id !== variant.id))}
                      >
                        Remove
                      </Button>
                    )}
                  </div>

                  {/* Size SKUs */}
                  <div className="overflow-x-auto rounded-lg border border-[var(--border-subtle)]">
                    <table className="w-full text-left text-xs">
                      <thead className="bg-[var(--bg-subtle)] text-[var(--text-muted)]">
                        <tr>
                          <th className="px-3 py-2 font-medium">Size</th>
                          <th className="px-3 py-2 font-medium">SKU</th>
                          <th className="px-3 py-2 font-medium">Stock</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[var(--border-subtle)]">
                        {variant.sizes.map((sz) => (
                          <tr key={sz.id}>
                            <td className="px-3 py-2 font-medium">{sz.sizeCode}</td>
                            <td className="px-3 py-2 font-mono text-[var(--text-secondary)]">{sz.sku || 'Pending'}</td>
                            <td className="px-3 py-2">{sz.stock}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>

                  {/* Media & 3D uploaders */}
                  <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
                    <label className="flex cursor-pointer flex-col items-center justify-center rounded-xl border border-dashed border-[var(--border-strong)] p-4 text-center hover:bg-[var(--bg-subtle)]/50">
                      <ImageIcon className="h-5 w-5 text-[var(--accent-gold)]" />
                      <span className="mt-1.5 text-xs font-medium">Upload Variant Images</span>
                      <span className="mt-0.5 text-[11px] text-[var(--text-muted)]">JPEG, PNG, WebP (max 8 MB)</span>
                      <input type="file" multiple accept="image/jpeg,image/png,image/webp" className="hidden" onChange={(e) => handleMediaSelect(variant.id, e)} />
                      {variant.imageNames.length > 0 && (
                        <span className="mt-2 text-[11px] text-[var(--accent-gold)]">{variant.imageNames.length} file(s) staged</span>
                      )}
                    </label>

                    <label className="flex cursor-pointer flex-col items-center justify-center rounded-xl border border-dashed border-[var(--border-strong)] p-4 text-center hover:bg-[var(--bg-subtle)]/50">
                      <Box className="h-5 w-5 text-[var(--accent-gold)]" />
                      <span className="mt-1.5 text-xs font-medium">Upload 3D GLB / GLTF</span>
                      <span className="mt-0.5 text-[11px] text-[var(--text-muted)]">Max 15 MB</span>
                      <input type="file" accept=".glb,.gltf" className="hidden" onChange={(e) => handleModel3dSelect(variant.id, e)} />
                      {variant.model3dFilename && (
                        <span className="mt-2 text-[11px] text-[var(--accent-gold)]">
                          {variant.model3dFilename} ({formatBytes(variant.model3dSizeBytes)})
                        </span>
                      )}
                    </label>
                  </div>
                </div>
              ))}
            </div>
          </Card>
        </div>

        {/* Right column: Pricing, Publishing, SEO */}
        <div className="space-y-6">
          <Card>
            <CardHeader title="Pricing (PKR)" />
            <div className="space-y-4 p-5">
              <Input label="Base Price (PKR)" type="number" value={basePrice} onChange={(e) => setBasePrice(e.target.value)} />
              <Input label="Compare-at Price (PKR)" type="number" value={compareAtPrice} onChange={(e) => setCompareAtPrice(e.target.value)} />
            </div>
          </Card>

          <Card>
            <CardHeader title="Publishing" />
            <div className="space-y-3 p-5">
              <label className="block text-xs font-medium text-[var(--text-secondary)]">Status</label>
              <select
                value={status}
                onChange={(e) => setStatus(e.target.value as 'DRAFT' | 'PUBLISHED' | 'ARCHIVED')}
                className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-surface)] px-3 py-2 text-sm"
              >
                <option value="DRAFT">DRAFT</option>
                <option value="PUBLISHED">PUBLISHED</option>
                <option value="ARCHIVED">ARCHIVED</option>
              </select>
            </div>
          </Card>

          <Card>
            <CardHeader title="SEO Metadata" />
            <div className="space-y-4 p-5">
              <Input label="SEO Title" value={seoTitle} onChange={(e) => setSeoTitle(e.target.value)} />
              <div>
                <label className="mb-1.5 block text-xs font-medium text-[var(--text-secondary)]">SEO Description</label>
                <textarea
                  rows={3}
                  value={seoDescription}
                  onChange={(e) => setSeoDescription(e.target.value)}
                  className="w-full rounded-lg border border-[var(--border-subtle)] bg-[var(--bg-surface)] p-2.5 text-xs"
                />
              </div>
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
}

export { Upload };
