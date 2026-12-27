import { queryOptions } from '@tanstack/react-query'
import { discoveryApi } from '@/api/client.ts'
import type { TrendingTimeWindow } from '@/api/generated'

export const popularSeriesQueryOptions = (page: number = 1) =>
  queryOptions({
    queryKey: ['series', 'popular', page],
    queryFn: () => discoveryApi.getPopularSeries({ page }),
  })

export const searchSeriesQueryOptions = (query: string, page: number = 1) =>
  queryOptions({
    queryKey: ['series', 'search', query, page],
    queryFn: () => discoveryApi.searchSeries({ query, page }),
  })

export const trendingSeriesQueryOptions = (timeWindow: TrendingTimeWindow, page: number = 1) =>
  queryOptions({
    queryKey: ['series', 'trending', timeWindow, page],
    queryFn: () => discoveryApi.getTrendingSeries({ page, trendingTimeWindow: timeWindow }),
  })
