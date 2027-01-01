import { Card, CardHeader, CardTitle } from '@/components/ui/card.tsx'
import type { ReactNode } from 'react'
import { Poster } from '@/features/shared/components/Poster.tsx'
import { WatchProgress } from '@/features/shared/components/WatchProgress.tsx'

interface SeriesCardProps {
  name: string
  backdropUrl: string | null
  action?: ReactNode
  titleLink?: ReactNode
  description?: string | null
  episodeCount?: number
  watchedCount?: number
}

export function SeriesCard({
  name,
  backdropUrl,
  description,
  action,
  titleLink,
  episodeCount,
  watchedCount,
}: SeriesCardProps) {
  return (
    <Card className="group relative isolate h-full w-full gap-0 overflow-hidden rounded-xl border border-border bg-card p-0 shadow-card transition duration-200 hover:-translate-y-0.5 hover:border-border-strong hover:shadow-card-hover has-[a:focus-visible]:ring-2 has-[a:focus-visible]:ring-ring/50">
      <div className="relative h-28 overflow-hidden bg-accent">
        <Poster src={backdropUrl} alt={name} />
      </div>

      {action && <div className="absolute top-3 right-3 z-20">{action}</div>}

      <div className="flex flex-1 flex-col p-4">
        <CardHeader className="gap-0 p-0">
          <CardTitle className="truncate text-[15px] font-semibold tracking-[-0.02em] [&_a]:after:absolute [&_a]:after:inset-0 [&_a]:focus-visible:underline [&_a]:focus-visible:outline-none">
            {titleLink ?? name}
          </CardTitle>
        </CardHeader>
        <p className="mt-1.5 line-clamp-2 min-h-10 text-xs leading-5 text-muted-foreground">
          {description}
        </p>

        {episodeCount !== undefined && watchedCount !== undefined && (
          <div className="mt-auto pt-4">
            <WatchProgress watched={watchedCount} total={episodeCount} />
          </div>
        )}
      </div>
    </Card>
  )
}
