import { queryOptions } from '@tanstack/react-query'
import { seasonApi } from '@/api/client.ts'

export const seasonListQueryOptions = (seriesId: string) =>
  queryOptions({
    queryKey: ['series', seriesId, 'seasons'],
    queryFn: () => seasonApi.getSeasons({ seriesId }),
  })

export const seasonQueryOptions = (seasonId: string) =>
  queryOptions({
    queryKey: ['seasons', seasonId],
    queryFn: () => seasonApi.getSeason({ id: seasonId }),
  })
