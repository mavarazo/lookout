import { createFileRoute, Link } from '@tanstack/react-router'
import { PageTitle } from '@/features/shared/components/PageTitle.tsx'
import { SubTitle } from '@/features/shared/components/SubTitle.tsx'
import { dashboardQueryOptions } from '@/features/dashboard/api/queries.ts'
import { Stat } from '@/features/shared/components/Stat.tsx'
import { ProgressStat } from '@/features/shared/components/ProgressStat.tsx'
import { SeriesCard } from '@/features/shared/components/SeriesCard.tsx'
import { format } from 'date-fns'
import { LucideArrowRight } from 'lucide-react'
import { AddToWatchlistButton } from '@/features/discovery/components/AddToWatchlistButton.tsx'
import { SeriesSort, TrendingTimeWindow } from '@/api/generated'
import { trendingSeriesQueryOptions } from '@/features/discovery/api/queries.ts'

export const Route = createFileRoute('/')({
  loader: async ({ context: { queryClient } }) => {
    const [data, trendingSeries] = await Promise.all([
      queryClient.query(dashboardQueryOptions()),
      queryClient.query(trendingSeriesQueryOptions(TrendingTimeWindow.Week)),
    ])
    return { data, trendingSeries }
  },
  component: RouteComponent,
})

function RouteComponent() {
  const { data, trendingSeries } = Route.useLoaderData()
  const watchProgress =
    data.stats.episodesTotal === 0
      ? 0
      : (data.stats.episodesWatched / data.stats.episodesTotal) * 100

  return (
    <div className="space-y-14">
      <PageTitle
        eyebrow="Your viewing at a glance"
        title="Your series and what’s new"
        description="Pick up where you left off, see new episodes, and track your viewing."
      />

      <section aria-label="Continue watching" className="space-y-3">
        <SubTitle title="Continue watching" />

        {data.continueWatching.length > 0 ? (
          <ul className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {data.continueWatching.map((item) => (
              <li key={item.seriesId}>
                <SeriesCard
                  name={item.seriesName || 'Untitled'}
                  backdropUrl={item.backdropW500Url}
                  description={[
                    `S${item.nextEpisodeSeasonNumber}E${item.nextEpisodeNumber}`,
                    item.nextEpisodeName,
                    item.nextEpisodeAirDate ? format(item.nextEpisodeAirDate, 'P') : null,
                  ]
                    .filter(Boolean)
                    .join(' · ')}
                  episodeCount={item.episodeCount}
                  watchedCount={item.episodeWatchedCount}
                  titleLink={
                    <Link
                      to="/series/$seriesId"
                      params={{ seriesId: item.seriesId }}
                      search={{ seriesSort: SeriesSort.RecentlyAdded, page: 1 }}
                    >
                      {item.seriesName || 'Untitled'}
                    </Link>
                  }
                />
              </li>
            ))}
          </ul>
        ) : (
          <p className="rounded-xl border border-border bg-card px-5 py-8 text-sm text-muted-foreground">
            Nothing in progress yet,{' '}
            <Link
              to="/discover"
              search={{
                feed: 'popular',
                trendingTimeWindow: TrendingTimeWindow.Day,
                query: '',
                page: 1,
              }}
            >
              discover something new.
            </Link>
          </p>
        )}
      </section>
      <section aria-label="Watch statistics" className="space-y-3">
        <SubTitle title="Watch statistics" />

        <div className="grid gap-3 md:grid-cols-3">
          <Stat label="Series" value={data.stats.seriesCount.toLocaleString()} />
          <Stat label="Episodes watched" value={data.stats.episodesWatched.toLocaleString()} />
          <ProgressStat
            label="Watch progress"
            value={Math.round(watchProgress)}
            description={`${data.stats.episodesWatched.toLocaleString()} of ${data.stats.episodesTotal.toLocaleString()} episodes watched`}
          />
        </div>
      </section>
      <section aria-label="Recently added" className="space-y-3">
        <SubTitle
          title="Recently added"
          action={
            <Link
              to="/series"
              search={{ seriesSort: SeriesSort.RecentlyAdded, page: 1 }}
              className="text-sm font-medium text-muted-foreground transition hover:text-foreground"
            >
              <LucideArrowRight className="size-4" /> View all
            </Link>
          }
        />

        {data.recentlyAdded.length > 0 ? (
          <ul className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {data.recentlyAdded.map((item) => (
              <li key={item.id}>
                <SeriesCard
                  name={item.name ?? 'Untitled'}
                  backdropUrl={item.backdropW500Url}
                  episodeCount={item.episodeCount}
                  watchedCount={item.episodeWatchedCount}
                  titleLink={
                    <Link
                      to="/series/$seriesId"
                      params={{ seriesId: item.id }}
                      search={{ seriesSort: SeriesSort.RecentlyAdded, page: 1 }}
                    >
                      {item.name ?? 'Untitled'}
                    </Link>
                  }
                />
              </li>
            ))}
          </ul>
        ) : (
          <p className="rounded-xl border border-border bg-card px-5 py-8 text-sm text-muted-foreground">
            No series to show right now.
          </p>
        )}
      </section>
      <section aria-label="Discover something" className="space-y-3">
        <SubTitle
          title="Discover something"
          action={
            <Link
              to="/discover"
              search={{
                feed: 'trending',
                trendingTimeWindow: TrendingTimeWindow.Week,
                query: '',
                page: 1,
              }}
              className="text-sm font-medium text-muted-foreground transition hover:text-foreground"
            >
              <LucideArrowRight className="size-4" /> Discover more
            </Link>
          }
        />

        <ul className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {trendingSeries.items.map((item) => (
            <li key={item.extId}>
              <SeriesCard
                name={item.name || item.originalName || 'Untitled'}
                backdropUrl={item.backdropW500Url}
                description={item.overview ?? ''}
                action={
                  <AddToWatchlistButton
                    id={item.extId}
                    name={item.name || item.originalName || 'Untitled'}
                    alreadyAdded={item.isAlreadyAdded}
                  />
                }
              />
            </li>
          ))}
        </ul>
      </section>
    </div>
  )
}
