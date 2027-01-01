import { createFileRoute, Link } from '@tanstack/react-router'
import { ExternalLink, Play, RotateCcw, Star } from 'lucide-react'
import { format } from 'date-fns'
import { PageTitle } from '@/features/shared/components/PageTitle.tsx'
import { seasonListQueryOptions } from '@/features/season/api/queries.ts'
import { seriesQueryOptions } from '@/features/series/api/queries.ts'
import { formatShortDuration } from '@/features/shared/formatDuration.ts'
import { formatCount, formatMeta } from '@/features/shared/formatText.ts'
import { Poster } from '@/features/shared/components/Poster.tsx'
import { SeasonCard } from '@/features/series/components/SeasonCard.tsx'
import { WatchStatusBadge } from '@/features/series/components/WatchStatusBadge.tsx'
import { SeriesWatchedButton } from '@/features/series/components/SeriesWatchedButton.tsx'
import { Progress } from '@/components/ui/progress.tsx'
import { buttonVariants } from '@/components/ui/button.tsx'

export const Route = createFileRoute('/series/$seriesId')({
  loader: async ({ context: { queryClient }, params: { seriesId } }) => {
    const [series, seasons] = await Promise.all([
      queryClient.query(seriesQueryOptions(seriesId)),
      queryClient.query(seasonListQueryOptions(seriesId)),
    ])

    return { series, seasons }
  },
  component: RouteComponent,
})

function seasonLabel(seasonNumber: number) {
  return seasonNumber === 0 ? 'Specials' : `Season ${seasonNumber}`
}

function RouteComponent() {
  const { series, seasons } = Route.useLoaderData()

  const title = series.name || series.originalName || 'Untitled'
  const orderedSeasons = [...seasons].sort((a, b) => {
    const aKey = a.seasonNumber === 0 ? Number.MAX_SAFE_INTEGER : a.seasonNumber
    const bKey = b.seasonNumber === 0 ? Number.MAX_SAFE_INTEGER : b.seasonNumber
    return aKey - bKey
  })

  const episodeCount = orderedSeasons.reduce((total, season) => total + season.episodeCount, 0)
  const watchedCount = orderedSeasons.reduce(
    (total, season) => total + season.episodeWatchedCount,
    0,
  )
  const watchProgress = episodeCount === 0 ? 0 : (watchedCount / episodeCount) * 100
  const allWatched = episodeCount > 0 && watchedCount === episodeCount

  const watchedRuntime = orderedSeasons.reduce(
    (total, season) =>
      total +
      (season.episodeCount === 0 || season.runtimeTotal === null
        ? 0
        : (season.runtimeTotal * season.episodeWatchedCount) / season.episodeCount),
    0,
  )

  const regularSeasons = orderedSeasons.filter((season) => season.seasonNumber > 0)
  const sequenceSeasons = regularSeasons.length > 0 ? regularSeasons : orderedSeasons
  const nextSeason = sequenceSeasons.find(
    (season) => season.episodeCount > 0 && season.episodeWatchedCount < season.episodeCount,
  )
  const firstSeason =
    sequenceSeasons.find((season) => season.episodeCount > 0) ?? sequenceSeasons[0]

  const meta = formatMeta([
    series.status,
    series.firstAirDate && `First aired ${format(series.firstAirDate, 'P')}`,
    series.lastAirDate && `Last aired ${format(series.lastAirDate, 'P')}`,
    series.originalName && series.originalName !== title && series.originalName,
  ])

  return (
    <div className="space-y-10 sm:space-y-14">
      <PageTitle
        title={title}
        breadcrumbs={{
          links: [
            {
              name: 'Series',
              link: <Link to="/series" />,
            },
          ],
          currentPage: { name: title },
        }}
      />

      <section className="grid grid-cols-[auto_minmax(0,1fr)] gap-x-5 gap-y-6 sm:gap-x-6 lg:gap-x-8">
        <div className="relative aspect-2/3 w-24 self-start overflow-hidden rounded-xl bg-accent sm:row-span-2 sm:w-40 lg:w-56">
          <Poster src={series.posterW500Url} alt={title} />
        </div>

        <div className="min-w-0 space-y-4 sm:col-start-2">
          <div className="flex flex-wrap items-center gap-x-3 gap-y-2">
            {series.watchStatus && <WatchStatusBadge status={series.watchStatus} />}

            {series.voteAverage != null && (
              <span className="inline-flex items-center gap-1 text-sm font-medium">
                <Star className="size-3.5 fill-current text-amber-500" aria-hidden="true" />
                {series.voteAverage.toFixed(1)}
                {series.voteCount != null && (
                  <span className="font-normal text-muted-foreground">
                    ({series.voteCount.toLocaleString()})
                  </span>
                )}
              </span>
            )}
          </div>

          {meta && <p className="text-sm text-muted-foreground">{meta}</p>}

          <div className="flex flex-wrap items-center gap-2">
            {nextSeason ? (
              <Link
                to="/seasons/$seasonId"
                params={{ seasonId: nextSeason.id }}
                className={buttonVariants()}
              >
                <Play data-icon="inline-start" />
                Continue · {seasonLabel(nextSeason.seasonNumber)}
              </Link>
            ) : (
              allWatched &&
              firstSeason && (
                <Link
                  to="/seasons/$seasonId"
                  params={{ seasonId: firstSeason.id }}
                  className={buttonVariants({ variant: 'outline' })}
                >
                  <RotateCcw data-icon="inline-start" />
                  Rewatch · {seasonLabel(firstSeason.seasonNumber)}
                </Link>
              )
            )}

            {episodeCount > 0 && <SeriesWatchedButton seriesId={series.id} watched={allWatched} />}
          </div>

          {episodeCount > 0 && (
            <div className="max-w-md space-y-2">
              <Progress value={watchProgress} size="sm" aria-label="Series watch progress" />
              <p className="text-xs text-muted-foreground">
                <span className="font-medium text-foreground">
                  {watchedCount.toLocaleString()} of {formatCount(episodeCount, 'episode')}
                </span>{' '}
                watched
                {watchedRuntime > 0 &&
                  ` · ~${formatShortDuration(Math.round(watchedRuntime))} watched`}
              </p>
            </div>
          )}
        </div>

        <div className="col-span-2 min-w-0 space-y-3 sm:col-span-1 sm:col-start-2 sm:row-start-2">
          {series.tagline && <p className="text-base font-medium italic">“{series.tagline}”</p>}

          {series.overview ? (
            <p className="max-w-prose leading-relaxed">{series.overview}</p>
          ) : (
            <p className="text-sm text-muted-foreground">No overview available for this series.</p>
          )}

          {series.homepage && (
            <a
              href={series.homepage}
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex items-center gap-1 text-sm font-medium text-secondary-foreground hover:underline"
            >
              Official site <ExternalLink className="size-3.5" aria-hidden="true" />
            </a>
          )}
        </div>
      </section>

      <section aria-label="Seasons" className="space-y-4">
        <div className="flex items-baseline justify-between gap-4">
          <h2 className="text-2xl font-semibold tracking-[-0.035em]">Seasons</h2>
          <p className="text-sm text-muted-foreground">
            {formatCount(orderedSeasons.length, 'season')}
          </p>
        </div>

        {orderedSeasons.length > 0 ? (
          <ul className="divide-y divide-border overflow-hidden rounded-xl border border-border bg-card shadow-card">
            {orderedSeasons.map((season) => (
              <li key={season.id}>
                <SeasonCard season={season} />
              </li>
            ))}
          </ul>
        ) : (
          <p className="rounded-xl border border-border bg-card px-5 py-8 text-sm text-muted-foreground">
            No seasons available for this series yet.
          </p>
        )}
      </section>
    </div>
  )
}
