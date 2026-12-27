import { Card } from '@/components/ui/card.tsx'
import { Progress } from '@/components/ui/progress.tsx'

interface StatProps {
  label: string
  value?: string
  progressValue?: number
  description?: string
}

export function Stat({ label, value, progressValue, description }: StatProps) {
  return (
    <Card className="gap-1 rounded-xl p-4 shadow-card">
      <p className="text-xs font-medium text-muted-foreground">{label}</p>
      <p className="text-xl font-semibold tracking-[-0.03em]">{value || progressValue}</p>
      {progressValue && <Progress value={progressValue} />}
      {description && <p>{description}</p>}
    </Card>
  )
}
