import { Poster } from '@/features/shared/components/Poster.tsx'
import { SeasonWatchedButton } from '@/features/series/components/SeasonWatchedButton.tsx'
import { format } from 'date-fns'
import { formatShortDuration } from '@/features/shared/formatDuration.ts'
import { WatchProgress } from '@/features/shared/components/WatchProgress.tsx'
import { Card } from '@/components/ui/card.tsx'
import type { SeasonOverview } from '@/api/generated'

interface SeasonCardProps {
  season: SeasonOverview
}

export function SeasonCard({ season }: SeasonCardProps) {
  return (
    <Card className="group relative w-full gap-0 rounded-xl border border-border bg-card p-0 shadow-card transition duration-200 hover:-translate-y-0.5 hover:border-border-strong hover:shadow-card-hover">
      <div className="relative aspect-2/3 overflow-hidden bg-accent">
        <Poster src={season.posterW500Url} alt={season.name ?? `Season ${season.seasonNumber}`} />
      </div>

      <div className="absolute top-3 right-3">
        <SeasonWatchedButton
          seasonId={season.id}
          watched={season.episodeCount > 0 && season.episodeWatchedCount === season.episodeCount}
        />
      </div>

      <div className="p-4">
        <h3 className="truncate text-[15px] font-semibold tracking-[-0.02em]">{season.name}</h3>
        <div className="mt-1 text-xs leading-5 text-muted-foreground">
          Season {season.seasonNumber}
          {season.airDate && ` · ${format(season.airDate, 'P')}`}
          {season.runtimeTotal && ` · ${formatShortDuration(season.runtimeTotal)}`}
        </div>
        <div className="mt-1 text-xs font-medium text-muted-foreground">
          <WatchProgress watched={season.episodeWatchedCount} total={season.episodeCount} />
        </div>
      </div>
    </Card>
  )
}
