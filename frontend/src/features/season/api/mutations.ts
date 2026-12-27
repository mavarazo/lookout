import { seasonApi } from '@/api/client.ts'

export async function setSeasonWatched(seasonId: string, watched: boolean): Promise<void> {
  await seasonApi.patchSeason({ id: seasonId, patchWatchedRequest: { watched } })
}
