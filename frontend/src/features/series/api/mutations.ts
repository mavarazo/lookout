import { seriesApi } from '@/api/client.ts'

export async function setSeriesWatched(seriesId: string, watched: boolean): Promise<void> {
  await seriesApi.patchSeries({ id: seriesId, patchSeriesRequest: { watched } })
}
