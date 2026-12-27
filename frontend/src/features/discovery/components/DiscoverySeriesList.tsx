import { useSuspenseQuery } from '@tanstack/react-query'
import { popularSeriesQueryOptions, trendingSeriesQueryOptions } from '../api/queries.ts'
import { AddToWatchlistButton } from './AddToWatchlistButton.tsx'
import { SeriesCard } from '@/features/shared/components/SeriesCard.tsx'
import { Button } from '@/components/ui/button.tsx'
import { ButtonGroup } from '@/components/ui/button-group.tsx'
import { PaginationControls } from '@/components/ui/pagination.tsx'
import type { TrendingTimeWindow } from '@/api/generated'

type DiscoveryFeed = 'popular' | 'trending'

interface DiscoverySeriesListProps {
  feed: DiscoveryFeed
  timeWindow: TrendingTimeWindow
  page: number
  onFeedChange: (feed: DiscoveryFeed, timeWindow: TrendingTimeWindow) => void
  onPageChange: (page: number) => void
}

export function DiscoverySeriesList({
  feed,
  timeWindow,
  page,
  onFeedChange,
  onPageChange,
}: DiscoverySeriesListProps) {
  const { data } = useSuspenseQuery(
    feed === 'popular'
      ? popularSeriesQueryOptions(page)
      : trendingSeriesQueryOptions(timeWindow, page),
  )

  return (
    <section aria-labelledby="discovery-list-title">
      <div className="mb-6 flex flex-col gap-5 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="mb-1 text-xs font-semibold tracking-[0.15em] text-muted-foreground uppercase">
            Explore
          </p>
          <h2 id="discovery-list-title" className="text-2xl font-semibold tracking-[-0.035em]">
            {feed === 'popular'
              ? 'Popular series'
              : `Trending ${timeWindow === 'day' ? 'today' : 'this week'}`}
          </h2>
          <p className="mt-1 text-sm text-muted-foreground">{data.totalElements} series</p>
        </div>

        <ButtonGroup aria-label="Series ranking">
          <Button
            type="button"
            size="sm"
            variant={feed === 'popular' ? 'secondary' : 'outline'}
            aria-pressed={feed === 'popular'}
            onClick={() => onFeedChange('popular', timeWindow)}
          >
            Popular
          </Button>
          <Button
            type="button"
            size="sm"
            variant={feed === 'trending' && timeWindow === 'day' ? 'secondary' : 'outline'}
            aria-pressed={feed === 'trending' && timeWindow === 'day'}
            onClick={() => onFeedChange('trending', 'day')}
          >
            Trending today
          </Button>
          <Button
            type="button"
            size="sm"
            variant={feed === 'trending' && timeWindow === 'week' ? 'secondary' : 'outline'}
            aria-pressed={feed === 'trending' && timeWindow === 'week'}
            onClick={() => onFeedChange('trending', 'week')}
          >
            Trending this week
          </Button>
        </ButtonGroup>
      </div>

      {data.items.length > 0 ? (
        <ul className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {data.items.map((item) => (
            <li key={item.extId}>
              <SeriesCard
                name={item.name || item.originalName || 'Untitled'}
                backdropUrl={item.backdropW500Url}
                description={item.overview}
                action={
                  item.extId && (
                    <AddToWatchlistButton
                      id={item.extId}
                      name={item.name || item.originalName || 'Untitled'}
                      alreadyAdded={item.isAlreadyAdded}
                    />
                  )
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

      {data.totalPages > 1 && (
        <PaginationControls
          className="mt-8"
          ariaLabel="Series pages"
          page={data.page}
          totalPages={data.totalPages}
          onPageChange={onPageChange}
        />
      )}
    </section>
  )
}
