import { Card } from '@/components/ui/card.tsx'
import { Progress } from '@/components/ui/progress.tsx'
import type { ReactNode } from 'react'

interface ProgressStatProps {
  label: string
  value: number
  description: ReactNode
}

export function ProgressStat({ label, value, description }: ProgressStatProps) {
  return (
    <Card className="gap-1 rounded-xl p-4 shadow-card">
      <p className="text-xs font-medium text-muted-foreground">{label}</p>
      <p className="text-xl font-semibold tracking-[-0.03em]">{value}%</p>
      <Progress className="mt-1" value={value}></Progress>
      <p className="text-xs text-muted-foreground">{description}</p>
    </Card>
  )
}
