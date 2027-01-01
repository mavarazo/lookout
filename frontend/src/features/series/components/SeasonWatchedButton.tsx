import { ActionStatusPill } from '@/features/shared/components/ActionStatusPill.tsx'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { setSeasonWatched } from '@/features/season/api/mutations.ts'
import { useRouter } from '@tanstack/react-router'

interface SeasonWatchedButtonProps {
  seasonId: string
  watched: boolean
  size?: 'sm' | 'default'
}

export function SeasonWatchedButton({ seasonId, watched, size }: SeasonWatchedButtonProps) {
  const queryClient = useQueryClient()
  const router = useRouter()
  const mutation = useMutation({
    mutationFn: (nextWatched: boolean) => setSeasonWatched(seasonId, nextWatched),
    onSuccess: async () => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['seasons'] }),
        queryClient.invalidateQueries({ queryKey: ['series'] }),
        queryClient.invalidateQueries({ queryKey: ['dashboard'] }),
      ])
      await router.invalidate()
    },
  })

  return (
    <ActionStatusPill
      active={watched}
      actionLabel="Mark watched"
      statusLabel="Watched"
      solidAction
      size={size}
      pending={mutation.isPending}
      ariaLabel={watched ? 'Mark season unwatched' : 'Mark season watched'}
      title={
        mutation.isError
          ? 'Could not save. Try again.'
          : 'Update watched status for every episode in this season'
      }
      onClick={() => mutation.mutate(!watched)}
    />
  )
}
