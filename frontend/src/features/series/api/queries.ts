import { queryOptions } from '@tanstack/react-query'
import { seriesApi } from '@/api/client.ts'
import type { SeriesSort, WatchStatus } from '@/api/generated'

export const seriesListQueryOptions = (
  seriesSort: SeriesSort,
  page: number = 1,
  watchStatus?: WatchStatus,
) =>
  queryOptions({
    queryKey: ['series', 'list', seriesSort, page, watchStatus],
    queryFn: () => seriesApi.getSeriesList({ page, pageSize: 20, seriesSort, watchStatus }),
  })

export const seriesQueryOptions = (id: string) =>
  queryOptions({
    queryKey: ['series', id],
    queryFn: () => seriesApi.getSeries({ id }),
  })
