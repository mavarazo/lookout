import { createFileRoute } from '@tanstack/react-router'
import { Suspense } from 'react'
import {
  popularSeriesQueryOptions,
  searchSeriesQueryOptions,
  trendingSeriesQueryOptions,
} from '../features/discovery/api/queries.ts'
import { DiscoverySeriesList } from '../features/discovery/components/DiscoverySeriesList.tsx'
import { DiscoverySearch } from '@/features/discovery/components/DiscoverySearch.tsx'
import { PageTitle } from '@/features/shared/components/PageTitle.tsx'
import { TrendingTimeWindow } from '@/api/generated'

export const Route = createFileRoute('/discover')({
  validateSearch: (search: Record<string, unknown>) => ({
    feed: search.feed === 'trending' ? ('trending' as const) : ('popular' as const),
    trendingTimeWindow: isTrendingTimeWindow(search.trendingTimeWindow)
      ? search.trendingTimeWindow
      : TrendingTimeWindow.Day,
    query: typeof search.query === 'string' ? search.query : '',
    page:
      Number.isInteger(Number(search.page)) && Number(search.page) > 0 ? Number(search.page) : 1,
  }),
  loaderDeps: ({ search: { feed, trendingTimeWindow, query, page } }) => ({
    feed,
    trendingTimeWindow,
    query,
    page,
  }),
  loader: async ({ context: { queryClient }, deps: { feed, trendingTimeWindow, query, page } }) => {
    if (query) {
      await queryClient.query(searchSeriesQueryOptions(query, page))
    } else if (feed === 'popular') {
      await queryClient.query(popularSeriesQueryOptions(page))
    } else {
      await queryClient.query(trendingSeriesQueryOptions(trendingTimeWindow, page))
    }
  },
  component: RouteComponent,
})

function isTrendingTimeWindow(value: unknown): value is TrendingTimeWindow {
  return Object.values(TrendingTimeWindow).includes(value as TrendingTimeWindow)
}

function RouteComponent() {
  const { feed, query, page, trendingTimeWindow } = Route.useSearch()
  const navigate = Route.useNavigate()

  return (
    <div className="space-y-14">
      <PageTitle
        eyebrow="Find your next series"
        title="Discover series"
        description="Search by title, or explore popular and trending series."
      />
      <div>
        <DiscoverySearch
          query={query}
          page={page}
          onSearch={(nextQuery) => {
            void navigate({ search: (previous) => ({ ...previous, query: nextQuery, page: 1 }) })
          }}
          onPageChange={(nextPage) => {
            void navigate({ search: (previous) => ({ ...previous, page: nextPage }) })
          }}
        />
      </div>

      {!query && (
        <Suspense fallback={<p className="text-sm text-muted-foreground">Loading series…</p>}>
          <DiscoverySeriesList
            feed={feed}
            timeWindow={trendingTimeWindow}
            page={page}
            onFeedChange={(nextFeed, timeWindow) => {
              void navigate({
                search: (previous) => ({
                  ...previous,
                  feed: nextFeed,
                  trendingTimeWindow: timeWindow,
                  page: 1,
                }),
              })
            }}
            onPageChange={(nextPage) => {
              void navigate({ search: (previous) => ({ ...previous, page: nextPage }) })
            }}
          />
        </Suspense>
      )}
    </div>
  )
}
