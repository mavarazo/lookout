import { createFileRoute, Link } from '@tanstack/react-router'
import { PageTitle } from '@/features/shared/components/PageTitle.tsx'
import { seasonListQueryOptions } from '@/features/season/api/queries.ts'
import { seriesQueryOptions } from '@/features/series/api/queries.ts'
import { format } from 'date-fns'
import { Stat } from '@/features/shared/components/Stat.tsx'
import { ProgressStat } from '@/features/shared/components/ProgressStat.tsx'
import { formatShortDuration } from '@/features/shared/formatDuration.ts'
import { Poster } from '@/features/shared/components/Poster.tsx'
import { SeasonCard } from '@/features/series/components/SeasonCard.tsx'
import { WatchStatusBadge } from '@/features/series/components/WatchStatusBadge.tsx'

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

function RouteComponent() {
  const { series, seasons } = Route.useLoaderData()

  const episodeCount = seasons.reduce((total, season) => total + season.episodeCount, 0)
  const watchedCount = seasons.reduce((total, season) => total + season.episodeWatchedCount, 0)
  const watchProgress = episodeCount === 0 ? 0 : (watchedCount / episodeCount) * 100
  const watchedRuntime = seasons.reduce(
    (total, season) =>
      total +
      (season.episodeCount === 0 || season.runtimeTotal === null
        ? 0
        : (season.runtimeTotal * season.episodeWatchedCount) / season.episodeCount),
    0,
  )
  return (
    <div className="space-y-14">
      <PageTitle
        title={series.name || series.originalName || 'Untitled'}
        breadcrumbs={{
          links: [
            {
              name: 'Series',
              link: <Link to="/series" />,
            },
          ],
          currentPage: { name: series.name || series.originalName || 'Untitled' },
        }}
      />

      <section className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div className="relative aspect-2/3 overflow-hidden rounded-xl bg-accent">
          <Poster
            src={series.posterW500Url}
            alt={series.name || series.originalName || 'Untitled'}
          />
        </div>
        <div className="col-span-3 space-y-4">
          <div className="flex flex-wrap items-center gap-x-3 gap-y-2">
            {series.watchStatus && <WatchStatusBadge status={series.watchStatus} />}
            <p className="text-sm text-muted-foreground">
              {series.firstAirDate && <span>First aired {format(series.firstAirDate, 'P')} ·</span>}{' '}
              Rating {series.voteAverage}
            </p>
          </div>
          <p className="leading-relaxed">{series.overview}</p>
        </div>
      </section>

      <section aria-label="Series statistics" className="space-y-3">
        <div className="grid gap-3 md:grid-cols-3">
          <Stat label="Seasons" value={(series.numberOfSeasons ?? 0).toLocaleString()} />
          <ProgressStat
            label="Watch progress"
            value={Math.round(watchProgress)}
            description={`${watchedCount.toLocaleString()} of ${episodeCount.toLocaleString()} episodes watched`}
          />
          <Stat
            label="Time watched (estimated)"
            value={formatShortDuration(Math.round(watchedRuntime))}
          />
        </div>
      </section>

      <section className="space-y-6">
        <h2 className="text-2xl font-semibold">Seasons</h2>
        <ul className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {seasons.map((season) => (
            <li key={season.id} className="relative">
              <Link to="/seasons/$seasonId" params={{ seasonId: season.id }}>
                <SeasonCard season={season} />
              </Link>
            </li>
          ))}
        </ul>
      </section>
    </div>
  )
}
