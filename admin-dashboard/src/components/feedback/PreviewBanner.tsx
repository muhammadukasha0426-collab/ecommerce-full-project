import { Info } from 'lucide-react';

export function PreviewBanner({ endpointNote }: { endpointNote: string }) {
  return (
    <div className="mb-5 flex items-start gap-3 rounded-xl border border-[var(--accent-gold)]/30 bg-[var(--accent-gold-soft)] px-4 py-3 text-xs text-[var(--text-primary)]">
      <Info className="mt-0.5 h-4 w-4 shrink-0 text-[var(--accent-gold)]" />
      <div>
        <span className="font-semibold">Development Preview UI:</span>{' '}
        <span className="text-[var(--text-secondary)]">{endpointNote}</span>
      </div>
    </div>
  );
}
