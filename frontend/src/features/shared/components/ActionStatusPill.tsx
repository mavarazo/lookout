import { Button } from '@/components/ui/button.tsx'
import { Check, Plus } from 'lucide-react'
import type { MouseEvent } from 'react'

interface ActionStatusPillProps {
  active: boolean
  actionLabel: string
  statusLabel: string
  solidAction?: boolean
  pending?: boolean
  disabled?: boolean
  ariaLabel?: string
  title?: string
  onClick: (event: MouseEvent<HTMLButtonElement>) => void
}

export function ActionStatusPill({
  active,
  actionLabel,
  statusLabel,
  solidAction = false,
  pending = false,
  disabled = false,
  ariaLabel,
  title,
  onClick,
}: ActionStatusPillProps) {
  return (
    <Button
      type="button"
      size="sm"
      variant={active ? 'secondary' : solidAction ? 'default' : 'outline'}
      onClick={onClick}
      disabled={disabled || pending}
      aria-pressed={active}
      aria-label={ariaLabel}
      title={title}
      className="h-7 rounded-full px-2.5 text-xs"
    >
      {active ? <Check data-icon="inline-start" /> : <Plus data-icon="inline-start" />}
      {pending ? 'Saving…' : active ? statusLabel : actionLabel}
    </Button>
  )
}
