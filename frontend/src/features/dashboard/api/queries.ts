import { queryOptions } from '@tanstack/react-query'
import { dashboardApi } from '@/api/client.ts'

export const dashboardQueryOptions = () =>
  queryOptions({
    queryKey: ['dashboard'],
    queryFn: () => dashboardApi.getDashboard(),
  })
