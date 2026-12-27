import { queryOptions } from '@tanstack/react-query'
import { episodeApi } from '@/api/client.ts'

export const episodeListQueryOptions = (seasonId: string) =>
  queryOptions({
    queryKey: ['seasons', seasonId, 'episodes'],
    queryFn: () => episodeApi.getEpisodes({ seasonId }),
  })
