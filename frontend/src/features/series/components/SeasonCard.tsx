import { format } from 'date-fns'
import { Link } from '@tanstack/react-router'
import type { SeasonOverview } from '@/api/generated'
import { Poster } from '@/features/shared/components/Poster.tsx'
import { Progress } from '@/components/ui/progress.tsx'
import { SeasonWatchedButton } from '@/features/series/components/SeasonWatchedButton.tsx'
import { formatShortDuration } from '@/features/shared/formatDuration.ts'
import { formatCount, formatMeta } from '@/features/shared/formatText.ts'

interface SeasonCardProps {
  season: SeasonOverview
}

export function SeasonCard({ season }: SeasonCardProps) {
  const seasonLabel = season.seasonNumber === 0 ? 'Specials' : `Season ${season.seasonNumber}`
  const title =
    season.name && season.name !== `Season ${season.seasonNumber}` ? season.name : seasonLabel

  const watched = season.episodeCount > 0 && season.episodeWatchedCount === season.episodeCount
  const progress =
    season.episodeCount === 0 ? 0 : (season.episodeWatchedCount / season.episodeCount) * 100

  const meta = formatMeta([
    season.airDate && format(season.airDate, 'yyyy'),
    formatCount(season.episodeCount, 'episode'),
    season.runtimeTotal != null && formatShortDuration(season.runtimeTotal),
  ])

  return (
    <div className="group relative flex items-center gap-4 px-4 py-3 transition-colors hover:bg-muted/50 has-[a:focus-visible]:ring-2 has-[a:focus-visible]:ring-ring/50 has-[a:focus-visible]:ring-inset">
      <div className="relative aspect-2/3 w-14 shrink-0 overflow-hidden rounded-lg bg-accent">
        <Poster src={season.posterW500Url} alt={title} />
      </div>

      <div className="min-w-0 flex-1 space-y-1.5">
        <div className="flex items-baseline justify-between gap-3">
          <h3 className="truncate text-[15px] font-semibold tracking-[-0.02em]">
            <Link
              to="/seasons/$seasonId"
              params={{ seasonId: season.id }}
              className="after:absolute after:inset-0 focus-visible:underline focus-visible:outline-none"
            >
              {title}
            </Link>
          </h3>
          <p className="hidden shrink-0 text-xs text-muted-foreground sm:block">{meta}</p>
        </div>

        <div className="flex items-center gap-3">
          <Progress
            value={progress}
            size="sm"
            aria-label={`${title} watch progress`}
            className="min-w-0 flex-1 gap-0"
          />
          <p className="shrink-0 text-xs font-medium text-muted-foreground tabular-nums">
            {season.episodeWatchedCount.toLocaleString()} / {season.episodeCount.toLocaleString()}
          </p>
          <span className="relative z-10 shrink-0">
            <SeasonWatchedButton seasonId={season.id} watched={watched} />
          </span>
        </div>

        <p className="text-xs text-muted-foreground sm:hidden">{meta}</p>
      </div>
    </div>
  )
}
