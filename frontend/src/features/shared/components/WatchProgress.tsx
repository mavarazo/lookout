import { Progress } from '@/components/ui/progress.tsx'
import { formatCount } from '@/features/shared/formatText.ts'

interface WatchProgressProps {
  watched: number
  total: number
}

export function WatchProgress({ watched, total }: WatchProgressProps) {
  const percent = total === 0 ? 0 : (watched / total) * 100

  return (
    <div className="w-full">
      <Progress className="my-1" value={percent} />
      <p className="text-xs text-muted-foreground">
        {watched.toLocaleString()} of {formatCount(total, 'episode')} watched
      </p>
    </div>
  )
}
