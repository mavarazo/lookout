import { WatchStatus } from '@/api/generated'
import { Badge } from '@/components/ui/badge.tsx'

const statusLabels: Record<
  WatchStatus,
  { label: string; variant: 'outline' | 'secondary' | 'default' | 'destructive' }
> = {
  [WatchStatus.Planned]: { label: 'Planned', variant: 'outline' },
  [WatchStatus.Watching]: { label: 'Watching', variant: 'secondary' },
  [WatchStatus.Completed]: { label: 'Completed', variant: 'default' },
  [WatchStatus.Dropped]: { label: 'Dropped', variant: 'destructive' },
}

export function WatchStatusBadge({ status }: { status: WatchStatus }) {
  const { label, variant } = statusLabels[status]
  return <Badge variant={variant}>{label}</Badge>
}
