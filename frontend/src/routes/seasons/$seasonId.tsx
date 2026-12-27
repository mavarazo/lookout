import { createFileRoute, Link } from '@tanstack/react-router'
import { seasonQueryOptions } from '@/features/season/api/queries.ts'
import { seriesQueryOptions } from '@/features/series/api/queries.ts'
import { PageTitle } from '@/features/shared/components/PageTitle.tsx'
import { format } from 'date-fns'
import { ProgressStat } from '@/features/shared/components/ProgressStat.tsx'
import { Stat } from '@/features/shared/components/Stat.tsx'
import { episodeListQueryOptions } from '@/features/episode/api/queries.ts'
import { formatShortDuration } from '@/features/shared/formatDuration.ts'
import { Card } from '@/components/ui/card.tsx'
import { EpisodeWatchedButton } from '@/features/episode/components/EpisodeWatchedButton.tsx'
import { Poster } from '@/features/shared/components/Poster.tsx'
import { SeriesSort } from '@/api/generated'

export const Route = createFileRoute('/seasons/$seasonId')({
  loader: async ({ context: { queryClient }, params: { seasonId } }) => {
    const [season, episodes] = await Promise.all([
      queryClient.query(seasonQueryOptions(seasonId)),
      queryClient.query(episodeListQueryOptions(seasonId)),
    ])
    const series = await queryClient.query(seriesQueryOptions(season.seriesId))

    return { season, episodes, series }
  },
  component: RouteComponent,
})

function RouteComponent() {
  const { season, episodes, series } = Route.useLoaderData()

  const episodeCount = episodes.length
  const watchedCount = episodes.filter((episode) => episode.watched).length
  const watchProgress = episodeCount === 0 ? 0 : (watchedCount / episodeCount) * 100
  const watchedRuntime = episodes
    .filter((episode) => episode.watched)
    .reduce((total, episode) => total + (episode.runtime ?? 0), 0)

  return (
    <div className="space-y-14">
      <PageTitle
        title={season.name ?? `Season ${season.seasonNumber}`}
        breadcrumbs={{
          links: [
            {
              name: 'Series',
              link: (
                <Link to="/series" search={{ seriesSort: SeriesSort.RecentlyAdded, page: 1 }} />
              ),
            },
            {
              name: series.name || series.originalName || 'Untitled',
              link: (
                <Link
                  to="/series/$seriesId"
                  params={{ seriesId: season.seriesId }}
                  search={{ seriesSort: SeriesSort.RecentlyAdded, page: 1 }}
                />
              ),
            },
          ],
          currentPage: { name: season.name ?? `Season ${season.seasonNumber}` },
        }}
      />

      <section className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div>
          <Poster src={season.posterW500Url} alt={season.name ?? 'Untitled'} />
        </div>
        <div className="col-span-3 space-y-4">
          <p className="text-sm text-muted-foreground">
            {season.airDate && <span>First aired {format(season.airDate, 'P')} ·</span>} Rating{' '}
            {season.voteAverage}
          </p>
          <p className="leading-relaxed">{season.overview}</p>
        </div>
      </section>

      <section aria-label="Season statistics" className="space-y-3">
        <div className="grid gap-3 md:grid-cols-3">
          <ProgressStat
            label="Watch progress"
            value={Math.round(watchProgress)}
            description={`${watchedCount.toLocaleString()} of ${episodeCount.toLocaleString()} episodes watched`}
          />
          <Stat label="Time watched (estimated)" value={formatShortDuration(watchedRuntime)} />
        </div>
      </section>

      <section className="space-y-6">
        <h2 className="text-2xl font-semibold">Episodes</h2>
        <ul className="grid grid-cols-1 gap-4">
          {episodes.map((episode) => (
            <li key={episode.id}>
              <Card className="h-full flex-row gap-0 overflow-hidden rounded-xl border border-border bg-card p-0 shadow-card transition-colors hover:border-border-strong">
                <div className="relative w-2/5 shrink-0 self-stretch bg-accent sm:w-1/3">
                  <Poster
                    src={episode.stillW500Url}
                    alt={episode.name ?? `Episode ${episode.episodeNumber}`}
                  />
                </div>
                <div className="min-w-0 flex-1 space-y-2.5 p-4">
                  <div className="flex items-start justify-between gap-3">
                    <div className="min-w-0">
                      <p className="text-xs font-medium tracking-wide text-muted-foreground">
                        Episode {episode.episodeNumber}
                      </p>
                      <h3 className="mt-1 leading-snug font-semibold">{episode.name}</h3>
                    </div>
                    <EpisodeWatchedButton
                      episodeId={episode.id}
                      airDate={episode.airDate}
                      watched={episode.watched}
                    />
                  </div>
                  {episode.overview && (
                    <p className="line-clamp-4 text-sm leading-relaxed text-muted-foreground">
                      {episode.overview}
                    </p>
                  )}
                  <p className="text-xs text-muted-foreground">
                    {episode.airDate && <span>{format(episode.airDate, 'P')} · </span>}
                    {episode.runtime && <span>{formatShortDuration(episode.runtime)}</span>}
                  </p>
                </div>
              </Card>
            </li>
          ))}
        </ul>
      </section>
    </div>
  )
}
