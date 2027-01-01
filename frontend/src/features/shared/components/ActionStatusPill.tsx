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
  size?: 'sm' | 'default'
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
  size = 'sm',
  ariaLabel,
  title,
  onClick,
}: ActionStatusPillProps) {
  return (
    <Button
      type="button"
      size={size}
      variant={active ? 'secondary' : solidAction ? 'default' : 'outline'}
      onClick={onClick}
      disabled={disabled || pending}
      aria-pressed={active}
      aria-label={ariaLabel}
      title={title}
      className="rounded-full"
    >
      {active ? <Check data-icon="inline-start" /> : <Plus data-icon="inline-start" />}
      {pending ? 'Saving…' : active ? statusLabel : actionLabel}
    </Button>
  )
}
