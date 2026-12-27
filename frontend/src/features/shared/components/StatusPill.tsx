import { buttonVariants } from '@/components/ui/button.tsx'
import { CalendarClock, Check, type LucideIcon, Play } from 'lucide-react'

interface StatusPillProps {
  status: 'completed' | 'in-progress' | 'upcoming'
}

const statusContent = {
  completed: { label: 'Completed', icon: Check },
  'in-progress': { label: 'In progress', icon: Play },
  upcoming: { label: 'Upcoming', icon: CalendarClock },
} satisfies Record<StatusPillProps['status'], { label: string; icon: LucideIcon }>

export function StatusPill({ status }: StatusPillProps) {
  const { label, icon: Icon } = statusContent[status]

  return (
    <span
      className={buttonVariants({
        variant: 'secondary',
        size: 'sm',
        className:
          'pointer-events-none h-7 cursor-default rounded-full bg-background px-2.5 text-xs text-primary-foreground',
      })}
    >
      <Icon data-icon="inline-start" />
      {label}
    </span>
  )
}
