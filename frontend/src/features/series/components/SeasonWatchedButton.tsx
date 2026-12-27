import { ActionStatusPill } from '@/features/shared/components/ActionStatusPill.tsx'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { setSeasonWatched } from '@/features/season/api/mutations.ts'
import { useRouter } from '@tanstack/react-router'

interface SeasonWatchedButtonProps {
  seasonId: string
  watched: boolean
}

export function SeasonWatchedButton({ seasonId, watched }: SeasonWatchedButtonProps) {
  const queryClient = useQueryClient()
  const router = useRouter()
  const mutation = useMutation({
    mutationFn: (nextWatched: boolean) => setSeasonWatched(seasonId, nextWatched),
    onSuccess: async () => {
      await Promise.all([
        await Promise.all([
          queryClient.invalidateQueries({ queryKey: ['seasons'] }),
          queryClient.invalidateQueries({ queryKey: ['series'] }),
          queryClient.invalidateQueries({ queryKey: ['dashboard'] }),
        ]),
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
      pending={mutation.isPending}
      ariaLabel={watched ? 'Mark season unwatched' : 'Mark season watched'}
      title="Update watched status for every episode in this season"
      onClick={(event) => {
        event.preventDefault()
        event.stopPropagation()
        mutation.mutate(!watched)
      }}
    />
  )
}
