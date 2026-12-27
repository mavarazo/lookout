import {
  Configuration,
  DashboardApi,
  DiscoveryApi,
  EpisodeApi,
  SeasonApi,
  SeriesApi,
} from '@/api/generated'

export const apiConfiguration = new Configuration({
  basePath: import.meta.env.VITE_API_BASE_URL ?? '',
})

export const dashboardApi = new DashboardApi(apiConfiguration)
export const discoveryApi = new DiscoveryApi(apiConfiguration)
export const seriesApi = new SeriesApi(apiConfiguration)
export const seasonApi = new SeasonApi(apiConfiguration)
export const episodeApi = new EpisodeApi(apiConfiguration)
