import { createFileRoute, Link } from '@tanstack/react-router'
import { Star } from 'lucide-react'
import { seasonQueryOptions } from '@/features/season/api/queries.ts'
import { seriesQueryOptions } from '@/features/series/api/queries.ts'
import { PageTitle } from '@/features/shared/components/PageTitle.tsx'
import { format } from 'date-fns'
import { episodeListQueryOptions } from '@/features/episode/api/queries.ts'
import { formatShortDuration } from '@/features/shared/formatDuration.ts'
import { formatCount, formatMeta } from '@/features/shared/formatText.ts'
import { Card } from '@/components/ui/card.tsx'
import { Progress } from '@/components/ui/progress.tsx'
import { EpisodeWatchedButton } from '@/features/episode/components/EpisodeWatchedButton.tsx'
import { Poster } from '@/features/shared/components/Poster.tsx'
import { SeasonWatchedButton } from '@/features/series/components/SeasonWatchedButton.tsx'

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
  const allWatched = episodeCount > 0 && watchedCount === episodeCount
  const watchedRuntime = episodes
    .filter((episode) => episode.watched)
    .reduce((total, episode) => total + (episode.runtime ?? 0), 0)
  const totalRuntime = episodes.reduce((total, episode) => total + (episode.runtime ?? 0), 0)

  const meta = formatMeta([
    season.airDate && `First aired ${format(season.airDate, 'P')}`,
    totalRuntime > 0 && formatShortDuration(totalRuntime),
  ])

  return (
    <div className="space-y-10 sm:space-y-14">
      <PageTitle
        title={season.name ?? `Season ${season.seasonNumber}`}
        breadcrumbs={{
          links: [
            {
              name: 'Series',
              link: <Link to="/series" />,
            },
            {
              name: series.name || series.originalName || 'Untitled',
              link: <Link to="/series/$seriesId" params={{ seriesId: season.seriesId }} />,
            },
          ],
          currentPage: { name: season.name ?? `Season ${season.seasonNumber}` },
        }}
      />

      <section className="grid grid-cols-[auto_minmax(0,1fr)] gap-x-5 gap-y-6 sm:gap-x-6 lg:gap-x-8">
        <div className="relative aspect-2/3 w-24 self-start overflow-hidden rounded-xl bg-accent sm:row-span-2 sm:w-40 lg:w-56">
          <Poster src={season.posterW500Url} alt={season.name ?? 'Untitled'} />
        </div>

        <div className="min-w-0 space-y-4 sm:col-start-2">
          <div className="flex flex-wrap items-center gap-x-3 gap-y-2">
            {season.voteAverage != null && (
              <span className="inline-flex items-center gap-1 text-sm font-medium">
                <Star className="size-3.5 fill-current text-amber-500" aria-hidden="true" />
                {season.voteAverage.toFixed(1)}
              </span>
            )}
            {meta && <p className="text-sm text-muted-foreground">{meta}</p>}
          </div>

          {episodeCount > 0 && (
            <div className="flex flex-wrap items-center gap-2">
              <SeasonWatchedButton seasonId={season.id} watched={allWatched} size="default" />
            </div>
          )}

          {episodeCount > 0 && (
            <div className="max-w-md space-y-2">
              <Progress value={watchProgress} size="sm" aria-label="Season watch progress" />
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
          {season.overview ? (
            <p className="max-w-prose leading-relaxed">{season.overview}</p>
          ) : (
            <p className="text-sm text-muted-foreground">No overview available for this season.</p>
          )}
        </div>
      </section>

      <section aria-label="Episodes" className="space-y-4">
        <div className="flex items-baseline justify-between gap-4">
          <h2 className="text-2xl font-semibold tracking-[-0.035em]">Episodes</h2>
          <p className="text-sm text-muted-foreground">{formatCount(episodes.length, 'episode')}</p>
        </div>

        {episodes.length > 0 ? (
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
                      {formatMeta([
                        episode.airDate && format(episode.airDate, 'P'),
                        episode.runtime != null && episode.runtime > 0
                          ? formatShortDuration(episode.runtime)
                          : null,
                      ])}
                    </p>
                  </div>
                </Card>
              </li>
            ))}
          </ul>
        ) : (
          <p className="rounded-xl border border-border bg-card px-5 py-8 text-sm text-muted-foreground">
            No episodes available for this season yet.
          </p>
        )}
      </section>
    </div>
  )
}
