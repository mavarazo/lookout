import { queryOptions } from '@tanstack/react-query'
import { seriesApi } from '@/api/client.ts'
import type { SeriesSort } from '@/api/generated'

export const seriesListQueryOptions = (seriesSort: SeriesSort, page: number = 1) =>
  queryOptions({
    queryKey: ['series', 'list', seriesSort, page],
    queryFn: () => seriesApi.getSeriesList({ page, pageSize: 20, seriesSort }),
  })

export const seriesQueryOptions = (id: string) =>
  queryOptions({
    queryKey: ['series', id],
    queryFn: () => seriesApi.getSeries({ id }),
  })
