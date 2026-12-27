import { episodeApi } from '@/api/client.ts'
import { ResponseError } from '@/api/generated'

export async function setEpisodeWatched(episodeId: string, watched: boolean): Promise<void> {
  try {
    await episodeApi.patchEpisode({ id: episodeId, patchWatchedRequest: { watched } })
  } catch (error) {
    if (error instanceof ResponseError && error.response.status === 409) {
      return
    }
    throw error
  }
}
