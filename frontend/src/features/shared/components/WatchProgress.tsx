import { Progress } from '@/components/ui/progress.tsx'

interface WatchProgressProps {
  watched: number
  total: number
}

export function WatchProgress({ watched, total }: WatchProgressProps) {
  return (
    <div className="w-full">
      <Progress
        className="my-1"
        value={watched === 0 || total === 0 ? 0 : Math.round((watched / total) * 100)}
      />
      <p className="text-xs text-muted-foreground">
        {watched.toLocaleString()} of {total.toLocaleString()} episodes watched
      </p>
    </div>
  )
}
