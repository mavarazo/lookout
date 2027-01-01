import { createFileRoute, Link, stripSearchParams } from '@tanstack/react-router'
import { PageTitle } from '@/features/shared/components/PageTitle.tsx'
import { seriesListQueryOptions } from '@/features/series/api/queries.ts'
import { SeriesCard } from '@/features/shared/components/SeriesCard.tsx'
import {
  Select,
  SelectContent,
  SelectGroup,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select.tsx'
import { PaginationControls } from '@/components/ui/pagination.tsx'
import { SeriesSort, WatchStatus } from '@/api/generated'
import { Button } from '@/components/ui/button.tsx'
import { ButtonGroup } from '@/components/ui/button-group.tsx'
import {
  defaultSeriesListSearch,
  isSeriesSort,
  resolveSeriesListSearch,
  validateSeriesListSearch,
} from '@/features/series/search.ts'

const sortOptions = [
  { value: SeriesSort.RecentlyAdded, label: 'Recently added' },
  { value: SeriesSort.TitleAsc, label: 'Title A–Z' },
  { value: SeriesSort.FirstAiredDesc, label: 'First aired: newest' },
  { value: SeriesSort.FirstAiredAsc, label: 'First aired: oldest' },
  { value: SeriesSort.PopularityDesc, label: 'Popularity' },
] satisfies { value: SeriesSort; label: string }[]

const watchStatusOptions = [
  { value: undefined, label: 'Active' },
  { value: WatchStatus.Planned, label: 'Planned' },
  { value: WatchStatus.Watching, label: 'Watching' },
  { value: WatchStatus.Completed, label: 'Completed' },
  { value: WatchStatus.Dropped, label: 'Dropped' },
] satisfies { value: WatchStatus | undefined; label: string }[]

export const Route = createFileRoute('/series/')({
  validateSearch: validateSeriesListSearch,
  search: {
    middlewares: [stripSearchParams(defaultSeriesListSearch)],
  },
  loaderDeps: ({ search }) => resolveSeriesListSearch(search),
  loader: ({ context: { queryClient }, deps }) =>
    queryClient.query(seriesListQueryOptions(deps.seriesSort, deps.page, deps.watchStatus)),
  component: RouteComponent,
})

function RouteComponent() {
  const data = Route.useLoaderData()
  const { seriesSort: selectedSort, watchStatus } = resolveSeriesListSearch(Route.useSearch())
  const navigate = Route.useNavigate()

  return (
    <div className="space-y-14">
      <PageTitle
        eyebrow="Episode progress"
        title="My Series"
        description="Track watched episodes and follow new releases for every series you add."
        breadcrumbs={{
          currentPage: { name: 'Series' },
        }}
      />

      <section>
        <div className="mb-5 flex flex-col items-center justify-end gap-3 sm:flex-row">
          <div className="w-full overflow-x-auto sm:w-auto">
            <ButtonGroup aria-label="Filter by watch status" className="mx-auto sm:mx-0">
              {watchStatusOptions.map((option) => (
                <Button
                  key={option.value ?? 'active'}
                  type="button"
                  size="sm"
                  variant={watchStatus === option.value ? 'secondary' : 'outline'}
                  aria-pressed={watchStatus === option.value}
                  onClick={() => {
                    void navigate({
                      search: (previous) => ({
                        ...previous,
                        watchStatus: option.value,
                        page: 1,
                      }),
                    })
                  }}
                >
                  {option.label}
                </Button>
              ))}
            </ButtonGroup>
          </div>

          <label htmlFor="series-sort" className="text-sm text-muted-foreground">
            Sort by
          </label>
          <Select
            items={sortOptions}
            value={selectedSort}
            onValueChange={(value) => {
              if (isSeriesSort(value)) {
                void navigate({
                  search: (previous) => ({ ...previous, seriesSort: value, page: 1 }),
                })
              }
            }}
          >
            <SelectTrigger id="series-sort" size="sm" className="w-45">
              <SelectValue placeholder="Sort by" />
            </SelectTrigger>
            <SelectContent>
              <SelectGroup>
                {sortOptions.map((option) => (
                  <SelectItem key={option.value} value={option.value}>
                    {option.label}
                  </SelectItem>
                ))}
              </SelectGroup>
            </SelectContent>
          </Select>
        </div>

        {data.items.length > 0 ? (
          <ul className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
            {data.items.map((item) => (
              <li key={item.id}>
                <SeriesCard
                  name={item.name ?? 'Untitled'}
                  backdropUrl={item.backdropW500Url}
                  description={item.overview ?? ''}
                  episodeCount={item.episodeCount}
                  watchedCount={item.episodeWatchedCount}
                  titleLink={
                    <Link to="/series/$seriesId" params={{ seriesId: item.id }}>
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

        {data.totalPages > 0 && (
          <PaginationControls
            className="mt-8"
            ariaLabel="Series pages"
            page={data.page}
            totalPages={data.totalPages}
            onPageChange={(nextPage) => {
              void navigate({ search: (previous) => ({ ...previous, page: nextPage }) })
            }}
          />
        )}
      </section>
    </div>
  )
}
