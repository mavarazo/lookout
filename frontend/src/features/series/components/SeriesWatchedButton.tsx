import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useRouter } from '@tanstack/react-router'
import { setSeriesWatched } from '@/features/series/api/mutations.ts'
import { ActionStatusPill } from '@/features/shared/components/ActionStatusPill.tsx'

interface SeriesWatchedButtonProps {
  seriesId: string
  watched: boolean
}

export function SeriesWatchedButton({ seriesId, watched }: SeriesWatchedButtonProps) {
  const queryClient = useQueryClient()
  const router = useRouter()
  const mutation = useMutation({
    mutationFn: (nextWatched: boolean) => setSeriesWatched(seriesId, nextWatched),
    onSuccess: async () => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['series'] }),
        queryClient.invalidateQueries({ queryKey: ['seasons'] }),
        queryClient.invalidateQueries({ queryKey: ['dashboard'] }),
      ])
      await router.invalidate()
    },
  })

  return (
    <ActionStatusPill
      active={watched}
      actionLabel="Mark all watched"
      statusLabel="All watched"
      size="default"
      pending={mutation.isPending}
      ariaLabel={watched ? 'Mark entire series unwatched' : 'Mark entire series watched'}
      title={
        mutation.isError
          ? 'Could not save. Try again.'
          : 'Update watched status for every episode in this series'
      }
      onClick={() => mutation.mutate(!watched)}
    />
  )
}
