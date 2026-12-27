import { createFileRoute, Link } from '@tanstack/react-router'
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
import { SeriesSort } from '@/api/generated'

const sortOptions = [
  { value: SeriesSort.RecentlyAdded, label: 'Recently added' },
  { value: SeriesSort.TitleAsc, label: 'Title A–Z' },
  { value: SeriesSort.FirstAiredDesc, label: 'First aired: newest' },
  { value: SeriesSort.FirstAiredAsc, label: 'First aired: oldest' },
  { value: SeriesSort.PopularityDesc, label: 'Popularity' },
] satisfies { value: SeriesSort; label: string }[]

export const Route = createFileRoute('/series/')({
  validateSearch: (search: Record<string, unknown>) => ({
    seriesSort: isSeriesSort(search.seriesSort) ? search.seriesSort : SeriesSort.RecentlyAdded,
    page:
      Number.isInteger(Number(search.page)) && Number(search.page) > 0 ? Number(search.page) : 1,
  }),
  loaderDeps: ({ search: { seriesSort, page } }) => ({ seriesSort, page }),
  loader: ({ context: { queryClient }, deps: { seriesSort, page } }) =>
    queryClient.query(seriesListQueryOptions(seriesSort, page)),
  component: RouteComponent,
})

function isSeriesSort(value: unknown): value is SeriesSort {
  return Object.values(SeriesSort).includes(value as SeriesSort)
}

function RouteComponent() {
  const data = Route.useLoaderData()
  const { seriesSort: selectedSort, page } = Route.useSearch()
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
        <div className="mb-5 flex items-center justify-end gap-3">
          <label htmlFor="series-sort" className="text-sm text-muted-foreground">
            Sort by
          </label>
          <Select
            items={sortOptions}
            value={selectedSort}
            onValueChange={(value) => {
              if (isSeriesSort(value)) {
                void navigate({ search: (previous) => ({ ...previous, seriesSort: value }) })
              }
            }}
          >
            <SelectTrigger id="series-sort" className="w-45">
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
                <Link
                  to="/series/$seriesId"
                  params={{ seriesId: item.id }}
                  search={{ seriesSort: selectedSort, page }}
                >
                  <SeriesCard
                    name={item.name ?? 'Untitled'}
                    backdropUrl={item.backdropW500Url}
                    description={item.overview ?? ''}
                    episodeCount={item.episodeCount}
                    watchedCount={item.episodeWatchedCount}
                  />
                </Link>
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
