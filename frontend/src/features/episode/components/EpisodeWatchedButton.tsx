import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useRouter } from '@tanstack/react-router'
import { ActionStatusPill } from '@/features/shared/components/ActionStatusPill.tsx'
import { setEpisodeWatched } from '@/features/episode/api/mutations.ts'

interface EpisodeWatchedButtonProps {
  episodeId: string
  airDate: Date | null
  watched: boolean
}

export function EpisodeWatchedButton({ episodeId, airDate, watched }: EpisodeWatchedButtonProps) {
  const queryClient = useQueryClient()
  const router = useRouter()
  const mutation = useMutation({
    mutationFn: (nextWatched: boolean) => setEpisodeWatched(episodeId, nextWatched),
    onSuccess: async () => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['seasons'] }),
        queryClient.invalidateQueries({ queryKey: ['series'] }),
        queryClient.invalidateQueries({ queryKey: ['dashboard'] }),
      ])
      await router.invalidate()
    },
  })

  const isAired = airDate != null && new Date(airDate).getTime() <= Date.now()

  return (
    <ActionStatusPill
      active={watched}
      actionLabel="Mark watched"
      statusLabel="Watched"
      solidAction
      pending={mutation.isPending}
      disabled={!watched && !isAired}
      ariaLabel={watched ? 'Mark episode unwatched' : 'Mark episode watched'}
      title={
        mutation.isError
          ? 'Could not save. Try again.'
          : !watched && !isAired
            ? 'Episode has not aired yet'
            : undefined
      }
      onClick={() => mutation.mutate(!watched)}
    />
  )
}
