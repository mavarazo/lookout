import { seriesApi } from '@/api/client.ts'

export async function addSeries(extId: number): Promise<void> {
  await seriesApi.createSeries({ createSeriesRequest: { extId } })
}
