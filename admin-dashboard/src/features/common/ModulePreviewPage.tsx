import { PageHeader } from '@/components/ui/PageHeader';
import { Card } from '@/components/ui/Card';
import { PreviewBanner } from '@/components/feedback/PreviewBanner';

export function ModulePreviewPage({
  title,
  description,
  endpointNote,
}: {
  title: string;
  description: string;
  endpointNote: string;
}) {
  return (
    <div>
      <PageHeader title={title} description={description} />
      <PreviewBanner endpointNote={endpointNote} />
      <Card className="p-8 text-center">
        <p className="font-serif text-lg font-medium text-[var(--text-primary)]">{title} Module Ready</p>
        <p className="mt-1.5 text-xs text-[var(--text-muted)]">
          Frontend route, permission guard, and layout shell are configured. Connect the corresponding backend
          endpoints in Command 04/06.
        </p>
      </Card>
    </div>
  );
}
