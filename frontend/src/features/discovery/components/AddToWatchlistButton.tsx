import { useMutation, useQueryClient } from '@tanstack/react-query'
import { addSeries } from '@/features/discovery/api/mutations.ts'
import { ActionStatusPill } from '@/features/shared/components/ActionStatusPill.tsx'
import { useRouter } from '@tanstack/react-router'

interface AddToWatchlistButtonProps {
  id: number
  name: string
  alreadyAdded?: boolean
}

export function AddToWatchlistButton({
  id,
  name,
  alreadyAdded = false,
}: AddToWatchlistButtonProps) {
  const queryClient = useQueryClient()
  const router = useRouter()
  const addSeriesResult = useMutation({
    mutationFn: addSeries,
    onSuccess: async () => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['series'] }),
        queryClient.invalidateQueries({ queryKey: ['dashboard'] }),
      ])
      await router.invalidate()
    },
  })

  const isAdded = alreadyAdded || addSeriesResult.isSuccess

  return (
    <ActionStatusPill
      active={isAdded}
      actionLabel="Watchlist"
      statusLabel="On your list"
      solidAction
      pending={addSeriesResult.isPending}
      disabled={isAdded}
      onClick={() => {
        if (!isAdded) addSeriesResult.mutate(id)
      }}
      aria-label={isAdded ? `${name} is on your watchlist` : `Add ${name} to watchlist`}
      title={addSeriesResult.isError ? 'Try adding again' : undefined}
    />
  )
}
