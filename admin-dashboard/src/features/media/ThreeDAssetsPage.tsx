import { useState, type ChangeEvent } from 'react';
import { Box, CheckCircle2, Layers, Trash2, Upload } from 'lucide-react';
import { PageHeader } from '@/components/ui/PageHeader';
import { Card, CardHeader } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { PreviewBanner } from '@/components/feedback/PreviewBanner';
import { useToastStore } from '@/stores/toastStore';
import { formatBytes } from '@/utils/format';

interface AssetItem {
  id: string;
  filename: string;
  sizeBytes: number;
  variant: string;
  status: 'READY' | 'PROCESSING';
  textureCount: number;
}

export function ThreeDAssetsPage() {
  const pushToast = useToastStore((s) => s.push);
  const [assets, setAssets] = useState<AssetItem[]>([
    { id: '1', filename: 'zari-emerald-suit.glb', sizeBytes: 3_240_000, variant: 'Emerald (#0B6B4F)', status: 'READY', textureCount: 3 },
    { id: '2', filename: 'noor-ivory-chiffon.glb', sizeBytes: 4_810_000, variant: 'Ivory (#F3EFE6)', status: 'READY', textureCount: 2 },
  ]);

  const handleUpload = (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (!file.name.toLowerCase().endsWith('.glb') && !file.name.toLowerCase().endsWith('.gltf')) {
      pushToast({ title: 'Unsupported file', description: 'Please select a .glb or .gltf file', variant: 'error' });
      return;
    }
    if (file.size > 15 * 1024 * 1024) {
      pushToast({ title: 'File exceeds 15 MB limit', variant: 'error' });
      return;
    }
    setAssets((prev) => [
      { id: crypto.randomUUID(), filename: file.name, sizeBytes: file.size, variant: 'Unassigned', status: 'PROCESSING', textureCount: 0 },
      ...prev,
    ]);
    pushToast({ title: '3D model staged in UI', description: 'Backend upload will connect in Command 04/06', variant: 'info' });
  };

  return (
    <div className="space-y-6">
      <PageHeader
        title="3D Assets & Textures"
        description="Manage GLB/GLTF garment models, PBR textures, and variant bindings."
        actions={
          <label className="inline-flex cursor-pointer items-center gap-2 rounded-lg bg-[var(--text-primary)] px-4 py-2 text-sm font-medium text-[var(--bg-canvas)] hover:opacity-90">
            <Upload className="h-4 w-4" />
            Upload GLB / GLTF
            <input type="file" accept=".glb,.gltf" className="hidden" onChange={handleUpload} />
          </label>
        }
      />

      <PreviewBanner endpointNote="3D asset endpoints (POST /api/v1/admin/variants/{vid}/model3d, POST /admin/model3d/{id}/textures) will be connected in Command 04/06." />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <CardHeader title="Registered 3D Models" description="Draco-compressed GLB/GLTF assets" />
          <div className="divide-y divide-[var(--border-subtle)]">
            {assets.map((asset) => (
              <div key={asset.id} className="flex flex-wrap items-center justify-between gap-4 p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-[var(--accent-gold-soft)] text-[var(--accent-gold)]">
                    <Box className="h-5 w-5" />
                  </div>
                  <div>
                    <p className="font-mono text-xs font-medium text-[var(--text-primary)]">{asset.filename}</p>
                    <p className="mt-0.5 text-[11px] text-[var(--text-muted)]">
                      {formatBytes(asset.sizeBytes)} • {asset.variant} • {asset.textureCount} textures
                    </p>
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  <Badge tone={asset.status === 'READY' ? 'success' : 'warning'}>
                    <CheckCircle2 className="mr-1 h-3 w-3" />
                    {asset.status}
                  </Badge>
                  <Button
                    variant="ghost"
                    size="sm"
                    icon={<Trash2 className="h-3.5 w-3.5" />}
                    onClick={() => setAssets((prev) => prev.filter((a) => a.id !== asset.id))}
                  >
                    Remove
                  </Button>
                </div>
              </div>
            ))}
          </div>
        </Card>

        <Card>
          <CardHeader title="3D Viewport" description="Future Three.js / R3F preview" />
          <div className="flex h-72 flex-col items-center justify-center p-6 text-center">
            <Layers className="h-10 w-10 text-[var(--accent-gold)]" />
            <p className="mt-3 text-sm font-medium text-[var(--text-primary)]">Three.js Preview Ready</p>
            <p className="mt-1 text-xs text-[var(--text-muted)]">
              Interactive WebGL garment inspection and PBR material/embroidery texture preview will mount here.
            </p>
          </div>
        </Card>
      </div>
    </div>
  );
}
