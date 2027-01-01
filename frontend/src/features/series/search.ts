import { SeriesSort, WatchStatus } from '@/api/generated'

export interface SeriesListSearch {
  seriesSort?: SeriesSort
  page?: number
  watchStatus?: WatchStatus
}

export interface ResolvedSeriesListSearch {
  seriesSort: SeriesSort
  page: number
  watchStatus?: WatchStatus
}

export const defaultSeriesListSearch = {
  seriesSort: SeriesSort.RecentlyAdded,
  page: 1,
} satisfies SeriesListSearch

export function validateSeriesListSearch(search: Record<string, unknown>): SeriesListSearch {
  const result: SeriesListSearch = {}

  if (isSeriesSort(search.seriesSort)) result.seriesSort = search.seriesSort
  if (isWatchStatus(search.watchStatus)) result.watchStatus = search.watchStatus

  const page = Number(search.page)
  if (Number.isInteger(page) && page > 0) result.page = page

  return result
}

export function resolveSeriesListSearch(search: SeriesListSearch): ResolvedSeriesListSearch {
  return {
    seriesSort: search.seriesSort ?? defaultSeriesListSearch.seriesSort,
    page: search.page ?? defaultSeriesListSearch.page,
    watchStatus: search.watchStatus,
  }
}

export function isSeriesSort(value: unknown): value is SeriesSort {
  return Object.values(SeriesSort).includes(value as SeriesSort)
}

function isWatchStatus(value: unknown): value is WatchStatus {
  return Object.values(WatchStatus).includes(value as WatchStatus)
}
